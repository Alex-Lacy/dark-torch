// Written by tools/sculpt.py from tools/creatures/garden_fledge_egg.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** An egg from the loft, and the basket it rides in on somebody's back. */
public class FledgeEggModel extends EntityModel<LivingEntityRenderState> {
    public FledgeEggModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition egg = root.addOrReplaceChild("egg",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        egg.addOrReplaceChild("shell_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, -9F, -5F, 1F, 7F, 10F)
                        .texOffs(100, 17).addBox(-4F, -9F, -5F, 4F, 7F, 1F)
                        .texOffs(110, 17).addBox(-4F, -9F, 4F, 4F, 7F, 1F)
                        .texOffs(20, 17).addBox(-4F, -2F, -4F, 4F, 2F, 8F),
                PartPose.offset(4F, 0F, 0F));
        egg.addOrReplaceChild("shell_right",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-1F, -9F, -5F, 1F, 7F, 10F)
                        .texOffs(46, 28).addBox(0F, -9F, -5F, 4F, 7F, 1F)
                        .texOffs(56, 28).addBox(0F, -9F, 4F, 4F, 7F, 1F)
                        .texOffs(44, 17).addBox(0F, -2F, -4F, 4F, 2F, 8F),
                PartPose.offset(-4F, 0F, 0F));
        egg.addOrReplaceChild("egg_cap",
                CubeListBuilder.create()
                        .texOffs(68, 17).addBox(-4F, -2F, -4F, 8F, 2F, 8F)
                        .texOffs(18, 38).addBox(-2F, -3F, -2F, 4F, 1F, 4F),
                PartPose.offset(0F, -9F, 0F));
        egg.addOrReplaceChild("plate",
                CubeListBuilder.create()
                        .texOffs(34, 38).addBox(-2F, 0F, 0F, 4F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -8F, 5F, 0.41888F, 0F, 0F));
        egg.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(54, 38).addBox(-2F, -1.5F, -0.5F, 4F, 3F, 1F),
                PartPose.offset(0F, -6.5F, 3.4F));
        PartDefinition basket = root.addOrReplaceChild("basket",
                CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-7F, 2F, 1F, 14F, 3F, 9F)
                        .texOffs(66, 28).addBox(-6F, 5F, 2F, 12F, 1F, 7F)
                        .texOffs(0, 28).addBox(-7F, 1F, 1F, 14F, 1F, 9F)
                        .texOffs(72, 38).addBox(-8F, 0F, 0F, 16F, 2F, 1F)
                        .texOffs(0, 46).addBox(-8F, 0F, 10F, 16F, 2F, 1F)
                        .texOffs(90, 0).addBox(-8F, 0F, 1F, 1F, 2F, 9F)
                        .texOffs(0, 17).addBox(7F, 0F, 1F, 1F, 2F, 9F),
                PartPose.offset(0F, 18F, 3F));
        basket.addOrReplaceChild("straw_1",
                CubeListBuilder.create()
                        .texOffs(64, 38).addBox(0F, -1.2F, 0F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-6.4F, 1F, 9.4F, 0.66323F, -0.24435F, 0F));
        basket.addOrReplaceChild("straw_2",
                CubeListBuilder.create()
                        .texOffs(44, 38).addBox(0F, -1.2F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(2.6F, 1.2F, 9.6F, 0.5236F, 0.17453F, 0.13963F));
        basket.addOrReplaceChild("straw_3",
                CubeListBuilder.create()
                        .texOffs(116, 38).addBox(0F, -1.2F, 0F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(6.6F, 1F, 6F, 0F, 0F, 0.48869F));
        basket.addOrReplaceChild("straw_4",
                CubeListBuilder.create()
                        .texOffs(34, 46).addBox(-3F, -1.2F, 0F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(-6.8F, 1.2F, 4F, 0F, 0.13963F, -0.59341F));
        root.addOrReplaceChild("straps",
                CubeListBuilder.create()
                        .texOffs(104, 28).addBox(-4F, -0.7F, -3.2F, 2F, 1F, 7F)
                        .texOffs(110, 0).addBox(-4F, 0.3F, -3.2F, 2F, 10F, 1F)
                        .texOffs(122, 0).addBox(-4F, 0.3F, 2.3F, 2F, 6F, 1F)
                        .texOffs(0, 38).addBox(2F, -0.7F, -3.2F, 2F, 1F, 7F)
                        .texOffs(116, 0).addBox(2F, 0.3F, -3.2F, 2F, 10F, 1F)
                        .texOffs(120, 17).addBox(2F, 0.3F, 2.3F, 2F, 6F, 1F)
                        .texOffs(106, 38).addBox(-2F, 4F, -3.1F, 4F, 2F, 1F)
                        .texOffs(122, 28).addBox(-1F, 3.5F, -3.5F, 2F, 3F, 1F),
                PartPose.offset(0F, 13F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
