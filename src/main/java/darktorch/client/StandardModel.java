package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class StandardModel extends EntityModel<LivingEntityRenderState> {
    public StandardModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition staff = root.addOrReplaceChild("staff", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -58.0F, -1.0F, 2.0F, 57.0F, 2.0F)
                .texOffs(10, 0).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F)
                .texOffs(24, 0).addBox(-2.0F, -58.5F, -2.0F, 4.0F, 3.0F, 4.0F)
                .texOffs(10, 12).addBox(-1.5F, -29.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(24, 9).addBox(-1.5F, -54.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(24, 9).addBox(-1.5F, -39.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(24, 9).addBox(-1.5F, -16.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(24, 9).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition ram = staff.addOrReplaceChild("ram", CubeListBuilder.create()
                .texOffs(42, 0).addBox(-1.5F, -4.0F, -2.0F, 3.0F, 3.0F, 6.0F)
                .texOffs(62, 0).addBox(-1.5F, -6.2F, -5.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(76, 0).addBox(-1.0F, -4.5F, -6.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(86, 0).addBox(-1.0F, -3.4F, 3.5F, 2.0F, 2.0F, 2.0F)
                .texOffs(98, 0).addBox(-2.5F, -6.5F, -4.0F, 1.0F, 4.0F, 4.0F)
                .texOffs(98, 0).addBox(1.5F, -6.5F, -4.0F, 1.0F, 4.0F, 4.0F)
                .texOffs(110, 0).addBox(-1.25F, -2.0F, -1.75F, 1.0F, 2.0F, 1.0F)
                .texOffs(110, 0).addBox(-1.25F, -2.0F, 2.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(110, 0).addBox(0.25F, -2.0F, -1.75F, 1.0F, 2.0F, 1.0F)
                .texOffs(110, 0).addBox(0.25F, -2.0F, 2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -58.0F, 0.0F));
        PartDefinition hoist = staff.addOrReplaceChild("hoist", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, -54.5F, -1.0F));
        PartDefinition field = hoist.addOrReplaceChild("field", CubeListBuilder.create()
                .texOffs(20, 64).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition middle = field.addOrReplaceChild("middle", CubeListBuilder.create()
                .texOffs(40, 64).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition seam = middle.addOrReplaceChild("seam", CubeListBuilder.create()
                .texOffs(60, 64).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition fork = seam.addOrReplaceChild("fork", CubeListBuilder.create()
                .texOffs(0, 94).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition tails = fork.addOrReplaceChild("tails", CubeListBuilder.create()
                .texOffs(20, 94).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition taper = tails.addOrReplaceChild("taper", CubeListBuilder.create()
                .texOffs(40, 94).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition points = taper.addOrReplaceChild("points", CubeListBuilder.create()
                .texOffs(60, 94).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 18.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
