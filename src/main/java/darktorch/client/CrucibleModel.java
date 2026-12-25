package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CrucibleModel extends EntityModel<LivingEntityRenderState> {
    public CrucibleModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition pot = root.addOrReplaceChild("pot", CubeListBuilder.create()
            .texOffs(62, 0).addBox(-24, -15, -14, 5, 4, 28)
            .texOffs(114, 122).addBox(-14, -15, -24, 28, 4, 5)
            .texOffs(222, 98).addBox(-19, -15, -19, 7, 4, 7)
            .texOffs(222, 98).addBox(-19, -15, 12, 7, 4, 7)
            .texOffs(62, 0).addBox(19, -15, -14, 5, 4, 28)
            .texOffs(114, 122).addBox(-14, -15, 19, 28, 4, 5)
            .texOffs(222, 98).addBox(12, -15, -19, 7, 4, 7)
            .texOffs(222, 98).addBox(12, -15, 12, 7, 4, 7)
            .texOffs(0, 0).addBox(-22, -11, -14, 3, 17, 28)
            .texOffs(56, 98).addBox(-14, -11, -22, 28, 17, 3)
            .texOffs(0, 98).addBox(-19, -11, -19, 7, 17, 7)
            .texOffs(0, 98).addBox(-19, -11, 12, 7, 17, 7)
            .texOffs(0, 0).addBox(19, -11, -14, 3, 17, 28)
            .texOffs(56, 98).addBox(-14, -11, 19, 28, 17, 3)
            .texOffs(0, 98).addBox(12, -11, -19, 7, 17, 7)
            .texOffs(0, 98).addBox(12, -11, 12, 7, 17, 7)
            .texOffs(128, 0).addBox(-23, 6, -14, 4, 4, 28)
            .texOffs(0, 133).addBox(-14, 6, -23, 28, 4, 4)
            .texOffs(0, 122).addBox(-19, 6, -19, 7, 4, 7)
            .texOffs(0, 122).addBox(-19, 6, 12, 7, 4, 7)
            .texOffs(128, 0).addBox(19, 6, -14, 4, 4, 28)
            .texOffs(0, 133).addBox(-14, 6, 19, 28, 4, 4)
            .texOffs(0, 122).addBox(12, 6, -19, 7, 4, 7)
            .texOffs(0, 122).addBox(12, 6, 12, 7, 4, 7)
            .texOffs(0, 45).addBox(-20, 10, -12, 40, 3, 24)
            .texOffs(28, 122).addBox(-12, 10, -20, 24, 3, 8)
            .texOffs(28, 122).addBox(-12, 10, 12, 24, 3, 8)
            .texOffs(128, 45).addBox(-16, 13, -12, 32, 2, 24)
            .texOffs(126, 133).addBox(-12, 13, -16, 24, 2, 4)
            .texOffs(126, 133).addBox(-12, 13, 12, 24, 2, 4)
            .texOffs(0, 72).addBox(-19, 8, -12, 38, 2, 24)
            .texOffs(180, 122).addBox(-12, 8, -19, 24, 2, 7)
            .texOffs(180, 122).addBox(-12, 8, 12, 24, 2, 7)
            .texOffs(28, 98).addBox(-24, -6, -6, 2, 12, 12)
            .texOffs(28, 98).addBox(22, -6, -6, 2, 12, 12)
            .texOffs(142, 98).addBox(-12, -11, -24, 4, 17, 2)
            .texOffs(142, 98).addBox(8, -11, -24, 4, 17, 2)
            .texOffs(190, 98).addBox(-5, -7, -24, 10, 10, 2)
            .texOffs(142, 98).addBox(-12, -11, 22, 4, 17, 2)
            .texOffs(142, 98).addBox(8, -11, 22, 4, 17, 2)
            .texOffs(190, 98).addBox(-5, -7, 22, 10, 10, 2),
            PartPose.offset(0, 9, 0));
        pot.addOrReplaceChild("lava", CubeListBuilder.create()
            .texOffs(0, 146).addBox(-12, 0, -19, 24, 1, 7)
            .texOffs(124, 72).addBox(-19, 0, -12, 38, 1, 24)
            .texOffs(64, 133).addBox(-12, 0, 12, 24, 1, 7),
            PartPose.offset(0, -13, 0));

        // Fixed pins carry the rotating cheek plates. Each pair of links spans 18.4 units.
        CubeListBuilder chains = CubeListBuilder.create()
            .texOffs(154, 98).addBox(-34, -4, -4, 10, 8, 8)
            .texOffs(154, 98).addBox(24, -4, -4, 10, 8, 8)
            .texOffs(118, 98).addBox(-36, -5, -5, 2, 10, 10)
            .texOffs(118, 98).addBox(34, -5, -5, 2, 10, 10);
        for (int i = 0; i < 3; i++) {
            linkPair(chains, -29, -64 + i * 18.4F);
            linkPair(chains, 29, -64 + i * 18.4F);
        }
        root.addOrReplaceChild("chains", chains, PartPose.offset(0, 9, 0));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void linkPair(CubeListBuilder links, float x, float y) {
        links
            .texOffs(214, 98).addBox(x - 4.5F, y + 2.0F, -1, 2, 10, 2)
            .texOffs(214, 98).addBox(x + 2.5F, y + 2.0F, -1, 2, 10, 2)
            .texOffs(182, 133).addBox(x - 4.5F, y + 0.0F, -1, 9, 2, 2)
            .texOffs(182, 133).addBox(x - 4.5F, y + 12.0F, -1, 9, 2, 2)
            .texOffs(214, 98).addBox(x - 1, y + 11.2F, -4.5F, 2, 10, 2)
            .texOffs(214, 98).addBox(x - 1, y + 11.2F, 2.5F, 2, 10, 2)
            .texOffs(92, 122).addBox(x - 1, y + 9.2F, -4.5F, 2, 2, 9)
            .texOffs(92, 122).addBox(x - 1, y + 21.2F, -4.5F, 2, 2, 9);
    }
}
