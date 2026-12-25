// Written by tools/sculpt.py from tools/creatures/upper_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A broken arc of wheelwork. It lies in the way. */
public class HindererModel extends EntityModel<LivingEntityRenderState> {
    public HindererModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition arc = body.addOrReplaceChild("arc",
                CubeListBuilder.create(),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition length0 = arc.addOrReplaceChild("length_0",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-9F, -9F, -7F, 18F, 11F, 14F)
                        .texOffs(152, 104).addBox(-8F, -11F, -5F, 16F, 3F, 10F)
                        .texOffs(112, 59).addBox(-9F, -5F, -8F, 18F, 4F, 16F)
                        .texOffs(204, 84).addBox(-2F, -14F, -2F, 4F, 11F, 4F)
                        .texOffs(130, 137).addBox(-12F, -7F, -5F, 4F, 3F, 4F)
                        .texOffs(146, 137).addBox(-12F, -4F, -2F, 4F, 3F, 4F)
                        .texOffs(162, 137).addBox(-12F, -1F, 1F, 4F, 3F, 4F),
                PartPose.offsetAndRotation(-42.0689F, -21.4352F, 0F, 0F, 0F, 0.94248F));
        arc.addOrReplaceChild("length_1",
                CubeListBuilder.create()
                        .texOffs(180, 0).addBox(-9F, -9F, -7F, 18F, 11F, 14F)
                        .texOffs(204, 104).addBox(-8F, -11F, -5F, 16F, 3F, 10F)
                        .texOffs(180, 59).addBox(-9F, -5F, -8F, 18F, 4F, 16F),
                PartPose.offsetAndRotation(-30.5648F, -9.93112F, 0F, 0F, 0F, 0.62832F));
        arc.addOrReplaceChild("length_2",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-9F, -9F, -7F, 18F, 11F, 14F)
                        .texOffs(0, 124).addBox(-8F, -11F, -5F, 16F, 3F, 10F)
                        .texOffs(0, 84).addBox(-9F, -5F, -8F, 18F, 4F, 16F)
                        .texOffs(220, 84).addBox(-2F, -20F, -2F, 4F, 11F, 4F),
                PartPose.offsetAndRotation(-16.0689F, -2.54506F, 0F, 0F, 0F, 0.31416F));
        arc.addOrReplaceChild("length_3",
                CubeListBuilder.create()
                        .texOffs(64, 34).addBox(-9F, -9F, -7F, 18F, 11F, 14F)
                        .texOffs(52, 124).addBox(-8F, -11F, -5F, 16F, 3F, 10F)
                        .texOffs(68, 84).addBox(-9F, -5F, -8F, 18F, 4F, 16F),
                PartPose.offset(0F, -0F, 0F));
        arc.addOrReplaceChild("length_4",
                CubeListBuilder.create()
                        .texOffs(128, 34).addBox(-9F, -9F, -7F, 18F, 11F, 14F)
                        .texOffs(104, 124).addBox(-8F, -11F, -5F, 16F, 3F, 10F)
                        .texOffs(136, 84).addBox(-9F, -5F, -8F, 18F, 4F, 16F)
                        .texOffs(236, 84).addBox(-2F, -20F, -2F, 4F, 11F, 4F),
                PartPose.offsetAndRotation(16.0689F, -2.54506F, 0F, 0F, 0F, -0.31416F));
        arc.addOrReplaceChild("length_5",
                CubeListBuilder.create()
                        .texOffs(192, 34).addBox(-9F, -9F, -7F, 18F, 11F, 14F)
                        .texOffs(156, 124).addBox(-8F, -11F, -5F, 16F, 3F, 10F)
                        .texOffs(0, 104).addBox(-9F, -5F, -8F, 18F, 4F, 16F),
                PartPose.offsetAndRotation(30.5648F, -9.93112F, 0F, 0F, 0F, -0.62832F));
        arc.addOrReplaceChild("length_6",
                CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-9F, -9F, -7F, 18F, 11F, 14F)
                        .texOffs(0, 137).addBox(-8F, -11F, -5F, 16F, 3F, 10F)
                        .texOffs(68, 104).addBox(-9F, -5F, -8F, 18F, 4F, 16F)
                        .texOffs(136, 104).addBox(-2F, -14F, -2F, 4F, 11F, 4F)
                        .texOffs(178, 137).addBox(8F, -7F, -5F, 4F, 3F, 4F)
                        .texOffs(194, 137).addBox(8F, -4F, -2F, 4F, 3F, 4F)
                        .texOffs(210, 137).addBox(8F, -1F, 1F, 4F, 3F, 4F),
                PartPose.offsetAndRotation(42.0689F, -21.4352F, 0F, 0F, 0F, -0.94248F));
        PartDefinition socket = arc.addOrReplaceChild("socket",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-10F, -10F, -6F, 20F, 20F, 12F)
                        .texOffs(0, 0).addBox(-8F, -12F, -5F, 16F, 24F, 10F),
                PartPose.offset(0F, -18F, 0F));
        socket.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(64, 59).addBox(-8F, -8F, -4F, 16F, 16F, 8F),
                PartPose.offset(0F, 0F, -3F));
        socket.addOrReplaceChild("lid_top",
                CubeListBuilder.create()
                        .texOffs(208, 124).addBox(-8.5F, -1F, -1F, 17F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8F, -8F, -1.501F, 0F, 0F));
        socket.addOrReplaceChild("lid_low",
                CubeListBuilder.create()
                        .texOffs(52, 137).addBox(-8.5F, -8F, -1F, 17F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 8F, -8F, 1.501F, 0F, 0F));
        PartDefinition chain0 = length0.addOrReplaceChild("chain_0",
                CubeListBuilder.create()
                        .texOffs(98, 137).addBox(-1.5F, 0F, -0.5F, 3F, 7F, 1F)
                        .texOffs(244, 0).addBox(-0.5F, 0F, -1.5F, 1F, 7F, 3F),
                PartPose.offsetAndRotation(-8F, -2F, 4F, 0F, 0F, 0.69813F));
        PartDefinition chain1 = chain0.addOrReplaceChild("chain_1",
                CubeListBuilder.create()
                        .texOffs(106, 137).addBox(-1.5F, 0F, -0.5F, 3F, 7F, 1F)
                        .texOffs(248, 59).addBox(-0.5F, 0F, -1.5F, 1F, 7F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, -0.17453F));
        PartDefinition chain2 = chain1.addOrReplaceChild("chain_2",
                CubeListBuilder.create()
                        .texOffs(114, 137).addBox(-1.5F, 0F, -0.5F, 3F, 7F, 1F)
                        .texOffs(246, 124).addBox(-0.5F, 0F, -1.5F, 1F, 7F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, -0.17453F));
        chain2.addOrReplaceChild("chain_3",
                CubeListBuilder.create()
                        .texOffs(122, 137).addBox(-1.5F, 0F, -0.5F, 3F, 7F, 1F)
                        .texOffs(90, 137).addBox(-0.5F, 0F, -1.5F, 1F, 7F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, -0.17453F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
