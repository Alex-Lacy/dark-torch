package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HindererModel extends EntityModel<LivingEntityRenderState> {
    public HindererModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition arc = body.addOrReplaceChild("arc", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6F, 14F, -8F, 12F, 5F, 16F),
                PartPose.offsetAndRotation(0F, -19F, 0F, 0F, 0F, 0F));

        // Tangent shoes on a 49-unit radius. The last pair still carry torn rails.
        arc.addOrReplaceChild("rightShoe0", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-5.5F, 0F, -7F, 11F, 6F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -8.15F, 10F, 3F, 16F),
                PartPose.offsetAndRotation(-9.672895F, 11.897913F, 0F, 0F, 0F, 0.226893F));
        arc.addOrReplaceChild("rightShoe1", CubeListBuilder.create()
                .texOffs(158, 0).addBox(-5.5F, -6F, -6.85F, 11F, 12F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -7.85F, 10F, 3F, 16F)
                .texOffs(208, 0).addBox(-1.5F, -3.5F, -9F, 3F, 3F, 18F)
                .texOffs(0, 26).addBox(-3.5F, -9F, -6F, 7F, 4F, 12F)
                .texOffs(38, 26).addBox(-2F, -15F, -3.5F, 4F, 8F, 7F),
                PartPose.offsetAndRotation(-18.172585F, 8.971235F, 0F, 0F, 0F, 0.436332F));
        arc.addOrReplaceChild("rightShoe2", CubeListBuilder.create()
                .texOffs(60, 26).addBox(-5.5F, -6F, -7F, 11F, 12F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -8.15F, 10F, 3F, 16F)
                .texOffs(208, 0).addBox(-1.5F, -3.5F, -9F, 3F, 3F, 18F),
                PartPose.offsetAndRotation(-25.878046F, 4.341327F, 0F, 0F, 0F, 0.645772F));
        arc.addOrReplaceChild("rightShoe3", CubeListBuilder.create()
                .texOffs(158, 0).addBox(-5.5F, -6F, -6.85F, 11F, 12F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -7.85F, 10F, 3F, 16F)
                .texOffs(208, 0).addBox(-1.5F, -3.5F, -9F, 3F, 3F, 18F)
                .texOffs(0, 26).addBox(-3.5F, -9F, -6F, 7F, 4F, 12F)
                .texOffs(110, 26).addBox(-2F, -16.5F, -3.5F, 4F, 11F, 7F),
                PartPose.offsetAndRotation(-32.452512F, -1.789462F, 0F, 0F, 0F, 0.855211F));
        arc.addOrReplaceChild("rightShoe4", CubeListBuilder.create()
                .texOffs(60, 26).addBox(-5.5F, -6F, -7F, 11F, 12F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -8.15F, 10F, 3F, 16F)
                .texOffs(208, 0).addBox(-1.5F, -3.5F, -9F, 3F, 3F, 18F)
                .texOffs(132, 26).addBox(-10F, -5F, -4.5F, 6F, 4F, 9F)
                .texOffs(162, 26).addBox(-7.5F, 0.5F, -1.5F, 3F, 5F, 5F)
                .texOffs(178, 26).addBox(-13F, 2F, -6.5F, 10F, 2F, 3F),
                PartPose.offsetAndRotation(-37.608647F, -9.153186F, 0F, 0F, 0F, 1.064651F));
        arc.addOrReplaceChild("leftShoe0", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-5.5F, 0F, -7F, 11F, 6F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -8.15F, 10F, 3F, 16F),
                PartPose.offsetAndRotation(9.672895F, 11.897913F, 0F, 0F, 0F, -0.226893F));
        arc.addOrReplaceChild("leftShoe1", CubeListBuilder.create()
                .texOffs(158, 0).addBox(-5.5F, -6F, -6.85F, 11F, 12F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -7.85F, 10F, 3F, 16F)
                .texOffs(208, 0).addBox(-1.5F, -3.5F, -9F, 3F, 3F, 18F)
                .texOffs(0, 26).addBox(-3.5F, -9F, -6F, 7F, 4F, 12F)
                .texOffs(38, 26).addBox(-2F, -15F, -3.5F, 4F, 8F, 7F),
                PartPose.offsetAndRotation(18.172585F, 8.971235F, 0F, 0F, 0F, -0.436332F));
        arc.addOrReplaceChild("leftShoe2", CubeListBuilder.create()
                .texOffs(60, 26).addBox(-5.5F, -6F, -7F, 11F, 12F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -8.15F, 10F, 3F, 16F)
                .texOffs(208, 0).addBox(-1.5F, -3.5F, -9F, 3F, 3F, 18F),
                PartPose.offsetAndRotation(25.878046F, 4.341327F, 0F, 0F, 0F, -0.645772F));
        arc.addOrReplaceChild("leftShoe3", CubeListBuilder.create()
                .texOffs(158, 0).addBox(-5.5F, -6F, -6.85F, 11F, 12F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -7.85F, 10F, 3F, 16F)
                .texOffs(208, 0).addBox(-1.5F, -3.5F, -9F, 3F, 3F, 18F)
                .texOffs(0, 26).addBox(-3.5F, -9F, -6F, 7F, 4F, 12F)
                .texOffs(110, 26).addBox(-2F, -16.5F, -3.5F, 4F, 11F, 7F),
                PartPose.offsetAndRotation(32.452512F, -1.789462F, 0F, 0F, 0F, -0.855211F));
        arc.addOrReplaceChild("leftShoe4", CubeListBuilder.create()
                .texOffs(60, 26).addBox(-5.5F, -6F, -7F, 11F, 12F, 14F)
                .texOffs(106, 0).addBox(-5F, 1.5F, -8.15F, 10F, 3F, 16F)
                .texOffs(208, 0).addBox(-1.5F, -3.5F, -9F, 3F, 3F, 18F)
                .texOffs(204, 26).addBox(2F, -5F, -4.5F, 10F, 4F, 9F)
                .texOffs(162, 26).addBox(4.5F, 0.5F, -1.5F, 3F, 5F, 5F)
                .texOffs(0, 52).addBox(5F, 2F, -6.5F, 6F, 2F, 3F),
                PartPose.offsetAndRotation(37.608647F, -9.153186F, 0F, 0F, 0F, -1.064651F));
        PartDefinition socket = arc.addOrReplaceChild("socket", CubeListBuilder.create()
                .texOffs(18, 52).addBox(-10F, -10F, 10F, 20F, 20F, 4F)
                .texOffs(66, 52).addBox(-3F, -3F, 13F, 6F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 3F, -8F, 0F, 0F, 0F));
        socket.addOrReplaceChild("bezel0", CubeListBuilder.create()
                .texOffs(86, 52).addBox(-6.5F, 11.6F, -3F, 13F, 4F, 16F)
                .texOffs(144, 52).addBox(-5F, 11.8F, -5.3F, 10F, 3F, 3F)
                .texOffs(170, 52).addBox(-1F, 12.3F, -6.6F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        socket.addOrReplaceChild("bezel1", CubeListBuilder.create()
                .texOffs(86, 52).addBox(-6.5F, 11.6F, -2.8F, 13F, 4F, 16F)
                .texOffs(144, 52).addBox(-5F, 11.8F, -5.15F, 10F, 3F, 3F)
                .texOffs(170, 52).addBox(-1F, 12.3F, -6.6F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.785398F));
        socket.addOrReplaceChild("bezel2", CubeListBuilder.create()
                .texOffs(86, 52).addBox(-6.5F, 11.6F, -3F, 13F, 4F, 16F)
                .texOffs(144, 52).addBox(-5F, 11.8F, -5.3F, 10F, 3F, 3F)
                .texOffs(170, 52).addBox(-1F, 12.3F, -6.6F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.570796F));
        socket.addOrReplaceChild("bezel3", CubeListBuilder.create()
                .texOffs(86, 52).addBox(-6.5F, 11.6F, -2.8F, 13F, 4F, 16F)
                .texOffs(144, 52).addBox(-5F, 11.8F, -5.15F, 10F, 3F, 3F)
                .texOffs(170, 52).addBox(-1F, 12.3F, -6.6F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.356194F));
        socket.addOrReplaceChild("bezel4", CubeListBuilder.create()
                .texOffs(86, 52).addBox(-6.5F, 11.6F, -3F, 13F, 4F, 16F)
                .texOffs(144, 52).addBox(-5F, 11.8F, -5.3F, 10F, 3F, 3F)
                .texOffs(170, 52).addBox(-1F, 12.3F, -6.6F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.141593F));
        socket.addOrReplaceChild("bezel5", CubeListBuilder.create()
                .texOffs(86, 52).addBox(-6.5F, 11.6F, -2.8F, 13F, 4F, 16F)
                .texOffs(144, 52).addBox(-5F, 11.8F, -5.15F, 10F, 3F, 3F)
                .texOffs(170, 52).addBox(-1F, 12.3F, -6.6F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.926991F));
        socket.addOrReplaceChild("bezel6", CubeListBuilder.create()
                .texOffs(86, 52).addBox(-6.5F, 11.6F, -3F, 13F, 4F, 16F)
                .texOffs(144, 52).addBox(-5F, 11.8F, -5.3F, 10F, 3F, 3F)
                .texOffs(170, 52).addBox(-1F, 12.3F, -6.6F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.712389F));
        socket.addOrReplaceChild("bezel7", CubeListBuilder.create()
                .texOffs(86, 52).addBox(-6.5F, 11.6F, -2.8F, 13F, 4F, 16F)
                .texOffs(144, 52).addBox(-5F, 11.8F, -5.15F, 10F, 3F, 3F)
                .texOffs(170, 52).addBox(-1F, 12.3F, -6.6F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.497787F));
        socket.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(178, 52).addBox(-6F, -6F, -5F, 12F, 12F, 10F)
                .texOffs(222, 52).addBox(-4F, -8F, -3F, 8F, 16F, 6F)
                .texOffs(0, 76).addBox(-8F, -4F, -2.85F, 16F, 8F, 6F)
                .texOffs(44, 76).addBox(-5F, -5F, -7F, 10F, 10F, 14F)
                .texOffs(92, 76).addBox(-4F, -4F, -8.5F, 8F, 8F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        socket.addOrReplaceChild("lid_top", CubeListBuilder.create()
                .texOffs(112, 76).addBox(-8F, -6F, -12F, 16F, 6F, 2F)
                .texOffs(148, 76).addBox(-7F, -9F, -11F, 14F, 3F, 3F)
                .texOffs(182, 76).addBox(-5F, -11F, -9.5F, 10F, 2F, 5F)
                .texOffs(0, 104).addBox(-9F, -7F, -11.5F, 2F, 7F, 9F)
                .texOffs(0, 104).addBox(7F, -7F, -11.5F, 2F, 7F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -1.500983F, 0F, 0F));
        socket.addOrReplaceChild("lid_low", CubeListBuilder.create()
                .texOffs(112, 76).addBox(-8F, 0F, -12F, 16F, 6F, 2F)
                .texOffs(148, 76).addBox(-7F, 6F, -11F, 14F, 3F, 3F)
                .texOffs(182, 76).addBox(-5F, 9F, -9.5F, 10F, 2F, 5F)
                .texOffs(0, 104).addBox(-9F, 0F, -11.5F, 2F, 7F, 9F)
                .texOffs(0, 104).addBox(7F, 0F, -11.5F, 2F, 7F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.500983F, 0F, 0F));
        socket.addOrReplaceChild("needle", CubeListBuilder.create()
                .texOffs(212, 76).addBox(-1F, -13F, -1F, 2F, 18F, 2F)
                .texOffs(220, 76).addBox(-3F, -10F, -0.9F, 6F, 2F, 2F)
                .texOffs(236, 76).addBox(-2F, -2F, -0.5F, 4F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 17F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
