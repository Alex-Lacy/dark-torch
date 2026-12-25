// Written by tools/sculpt.py from tools/creatures/beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A ring a hand across, with an eye on each side of it. */
public class WheelMiteModel extends EntityModel<LivingEntityRenderState> {
    public WheelMiteModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition ring = body.addOrReplaceChild("ring",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, 0F));
        ring.addOrReplaceChild("piece_0",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -1F, -2F, 3F, 2F, 4F)
                        .texOffs(56, 0).addBox(-1F, 1F, -0.5F, 2F, 1F, 1F),
                PartPose.offset(0F, 3.9F, 0F));
        ring.addOrReplaceChild("piece_1",
                CubeListBuilder.create()
                        .texOffs(14, 0).addBox(-1.5F, -1F, -2F, 3F, 2F, 4F)
                        .texOffs(56, 6).addBox(-1F, 1F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 2.75772F, 2.75772F, 0.7854F, 0F, 0F));
        ring.addOrReplaceChild("piece_2",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-1.5F, -1F, -2F, 3F, 2F, 4F)
                        .texOffs(14, 12).addBox(-1F, 1F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 2.38806e-16F, 3.9F, 1.5708F, 0F, 0F));
        ring.addOrReplaceChild("piece_3",
                CubeListBuilder.create()
                        .texOffs(42, 0).addBox(-1.5F, -1F, -2F, 3F, 2F, 4F)
                        .texOffs(20, 12).addBox(-1F, 1F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.75772F, 2.75772F, 2.3562F, 0F, 0F));
        ring.addOrReplaceChild("piece_4",
                CubeListBuilder.create()
                        .texOffs(0, 6).addBox(-1.5F, -1F, -2F, 3F, 2F, 4F)
                        .texOffs(26, 12).addBox(-1F, 1F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -3.9F, 4.77612e-16F, 3.1416F, 0F, 0F));
        ring.addOrReplaceChild("piece_5",
                CubeListBuilder.create()
                        .texOffs(14, 6).addBox(-1.5F, -1F, -2F, 3F, 2F, 4F)
                        .texOffs(32, 12).addBox(-1F, 1F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.75772F, -2.75772F, 3.927F, 0F, 0F));
        ring.addOrReplaceChild("piece_6",
                CubeListBuilder.create()
                        .texOffs(28, 6).addBox(-1.5F, -1F, -2F, 3F, 2F, 4F)
                        .texOffs(38, 12).addBox(-1F, 1F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -7.16418e-16F, -3.9F, 4.7124F, 0F, 0F));
        ring.addOrReplaceChild("piece_7",
                CubeListBuilder.create()
                        .texOffs(42, 6).addBox(-1.5F, -1F, -2F, 3F, 2F, 4F)
                        .texOffs(44, 12).addBox(-1F, 1F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 2.75772F, -2.75772F, 5.4978F, 0F, 0F));
        ring.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-2F, -1.2F, -1.5F, 4F, 2F, 3F),
                PartPose.offset(0F, -3.9F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
