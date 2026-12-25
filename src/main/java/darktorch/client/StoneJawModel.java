package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class StoneJawModel extends EntityModel<LivingEntityRenderState> {
    public StoneJawModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition reliquary = root.addOrReplaceChild("reliquary", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8F, -2F, -7F, 16F, 2F, 14F)
                .texOffs(60, 0).addBox(-7F, -4F, -6F, 14F, 2F, 12F)
                .texOffs(0, 16).addBox(-7.5F, -5F, -6.5F, 15F, 1F, 13F)
                .texOffs(56, 16).addBox(-6F, -6F, -5F, 12F, 1F, 10F),
                PartPose.offset(0F, 24F, 0F));

        PartDefinition south = reliquary.addOrReplaceChild("south", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-7F, -2F, -1.5F, 14F, 3F, 3F)
                .texOffs(34, 30).addBox(-6F, -8F, -1F, 12F, 6F, 2F)
                .texOffs(62, 30).addBox(-6.5F, -9F, -1.5F, 13F, 1F, 3F)
                .texOffs(94, 30).addBox(-5F, -11F, -1F, 10F, 2F, 4F)
                .texOffs(0, 38).addBox(-4F, -12F, -1F, 8F, 1F, 6F)
                .texOffs(28, 38).addBox(-2F, -13F, -1F, 4F, 1F, 6F)
                .texOffs(48, 38).addBox(-1F, -8F, -2F, 2F, 6F, 1F)
                .texOffs(54, 38).addBox(-3F, -6F, -2.1F, 6F, 2F, 1F)
                .texOffs(68, 38).addBox(-5F, -9F, 2F, 2F, 3F, 3F)
                .texOffs(78, 38).addBox(3F, -9F, 2F, 2F, 3F, 3F),
                PartPose.offset(0F, -5F, -5F));

        PartDefinition north = reliquary.addOrReplaceChild("north", CubeListBuilder.create()
                .texOffs(88, 38).addBox(-7F, -2F, -1.5F, 14F, 3F, 3F)
                .texOffs(0, 45).addBox(-6F, -8F, -1F, 12F, 6F, 2F)
                .texOffs(28, 45).addBox(-6.5F, -9F, -1.5F, 13F, 1F, 3F)
                .texOffs(60, 45).addBox(-5F, -11F, -3F, 10F, 2F, 4F)
                .texOffs(88, 45).addBox(-4F, -12F, -5F, 8F, 1F, 6F)
                .texOffs(0, 53).addBox(-2F, -13F, -5F, 4F, 1F, 6F)
                .texOffs(20, 53).addBox(-1F, -8F, 1F, 2F, 6F, 1F)
                .texOffs(26, 53).addBox(-3F, -6F, 1.1F, 6F, 2F, 1F)
                .texOffs(40, 53).addBox(-5F, -9F, -5F, 2F, 3F, 3F)
                .texOffs(50, 53).addBox(3F, -9F, -5F, 2F, 3F, 3F),
                PartPose.offset(0F, -5F, 5F));

        return LayerDefinition.create(mesh, 128, 64);
    }
}
