// Written by tools/sculpt.py from tools/creatures/folk.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** From forty blocks it is a line of soldiers. */
public class MillSheepModel extends EntityModel<LivingEntityRenderState> {
    public MillSheepModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(56, 30).addBox(-4F, -8F, -6F, 8F, 2F, 12F)
                        .texOffs(72, 0).addBox(-6F, -6F, -8F, 12F, 3F, 16F)
                        .texOffs(12, 0).addBox(-6F, -3F, -9F, 12F, 2F, 18F)
                        .texOffs(0, 30).addBox(-6F, -1F, -8F, 12F, 3F, 16F)
                        .texOffs(0, 49).addBox(-4F, 2F, -6F, 8F, 2F, 12F),
                PartPose.offset(0F, -13F, 0F));
        PartDefinition neck = trunk.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(96, 30).addBox(-3F, -6F, -4F, 6F, 8F, 6F),
                PartPose.offsetAndRotation(0F, -4F, -8F, 0.34907F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(40, 49).addBox(-2.5F, -3F, -6F, 5F, 5F, 7F)
                        .texOffs(0, 75).addBox(-3F, -5F, -3F, 6F, 3F, 5F)
                        .texOffs(86, 75).addBox(-2F, -0.4F, -7F, 4F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -5F, -3F, -0.34907F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(22, 75).addBox(-1.5F, 0F, -4.4F, 3F, 1F, 5F),
                PartPose.offset(0F, 2F, -2F));
        head.addOrReplaceChild("basin",
                CubeListBuilder.create()
                        .texOffs(22, 63).addBox(-4F, -2F, -4F, 8F, 2F, 8F)
                        .texOffs(54, 63).addBox(-3F, -5F, -3F, 6F, 3F, 6F)
                        .texOffs(98, 75).addBox(-0.5F, -8F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -4.6F, -0.5F, -0.13963F, 0F, 0.15708F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(108, 75).addBox(0F, -1F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(2.5F, -1.5F, -1F, 0F, 0F, 0.31416F));
        body.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(64, 49).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F)
                        .texOffs(112, 49).addBox(-2F, -2F, -2F, 4F, 5F, 4F)
                        .texOffs(38, 75).addBox(-1.6F, 7.4F, -1.8F, 3F, 2F, 3F),
                PartPose.offset(3.2F, -9F, -6F));
        body.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(76, 49).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F)
                        .texOffs(78, 63).addBox(-2F, -2F, -2F, 4F, 5F, 4F)
                        .texOffs(50, 75).addBox(-1.6F, 7.4F, -1.8F, 3F, 2F, 3F),
                PartPose.offset(3.2F, -9F, 6F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(118, 75).addBox(-4F, -1F, -0.5F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(-2.5F, -1.5F, -1F, 0F, 0F, -0.31416F));
        body.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(88, 49).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F)
                        .texOffs(94, 63).addBox(-2F, -2F, -2F, 4F, 5F, 4F)
                        .texOffs(62, 75).addBox(-1.6F, 7.4F, -1.8F, 3F, 2F, 3F),
                PartPose.offset(-3.2F, -9F, -6F));
        body.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(100, 49).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F)
                        .texOffs(110, 63).addBox(-2F, -2F, -2F, 4F, 5F, 4F)
                        .texOffs(74, 75).addBox(-1.6F, 7.4F, -1.8F, 3F, 2F, 3F),
                PartPose.offset(-3.2F, -9F, 6F));
        trunk.addOrReplaceChild("spear",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -27F, -0.5F, 1F, 29F, 1F)
                        .texOffs(120, 30).addBox(-1F, -30F, -0.5F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(3F, -7F, 1F, -0.069813F, 0F, 0.12217F));
        trunk.addOrReplaceChild("spear_b",
                CubeListBuilder.create()
                        .texOffs(8, 0).addBox(-0.5F, -21F, -0.5F, 1F, 23F, 1F)
                        .texOffs(102, 75).addBox(-1F, -23F, -0.5F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-3F, -7F, 4F, 0.13963F, 0F, -0.15708F));
        PartDefinition lath = trunk.addOrReplaceChild("lath",
                CubeListBuilder.create()
                        .texOffs(4, 0).addBox(-0.5F, -25F, -0.5F, 1F, 27F, 1F)
                        .texOffs(0, 83).addBox(-3F, -21F, -0.4F, 6F, 1F, 1F),
                PartPose.offsetAndRotation(-1F, -7F, -3F, 0.05236F, 0F, 0.017453F));
        lath.addOrReplaceChild("sail",
                CubeListBuilder.create()
                        .texOffs(0, 63).addBox(0F, 0F, 0.2F, 10F, 11F, 1F),
                PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0.41888F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
