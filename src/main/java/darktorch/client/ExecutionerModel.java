package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ExecutionerModel extends EntityModel<LivingEntityRenderState> {
    public ExecutionerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition trunk = root.addOrReplaceChild("trunk", CubeListBuilder.create()
                .texOffs(148, 0).addBox(-10.0F, -18.0F, -7.0F, 20.0F, 23.0F, 14.0F)
                .texOffs(0, 72).addBox(-14.5F, -30.0F, -8.5F, 29.0F, 16.0F, 17.0F)
                .texOffs(110, 134).addBox(-16.0F, -32.0F, -8.7F, 32.0F, 8.0F, 19.0F)
                .texOffs(0, 137).addBox(-11.5F, -33.0F, -12.0F, 23.0F, 5.0F, 20.0F)
                .texOffs(0, 162).addBox(-11.5F, -6.0F, -8.5F, 23.0F, 7.0F, 17.0F)
                .texOffs(24, 238).addBox(-3.5F, -5.2F, -10.8F, 7.0F, 6.0F, 3.0F)
                .texOffs(0, 226).addBox(-4.0F, -27.0F, -12.0F, 8.0F, 9.0F, 4.0F)
                .texOffs(226, 184).addBox(-5.5F, -2.0F, -10.2F, 11.0F, 20.0F, 2.0F)
                .texOffs(204, 104).addBox(-13.0F, 0.0F, -6.75F, 6.0F, 15.0F, 15.0F)
                .texOffs(146, 237).addBox(-14.0F, -29.0F, -11.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(104, 186).addBox(-10.0F, -24.0F, -9.0F, 4.0F, 19.0F, 2.0F)
                .texOffs(204, 104).addBox(7.0F, 0.0F, -6.75F, 6.0F, 15.0F, 15.0F)
                .texOffs(146, 237).addBox(10.0F, -29.0F, -11.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(104, 186).addBox(6.0F, -24.0F, -9.0F, 4.0F, 19.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.157F, 0.0F, 0.0F));
        PartDefinition head = trunk.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(92, 73).addBox(-8.5F, -15.0F, -8.0F, 17.0F, 17.0F, 16.0F)
                .texOffs(0, 210).addBox(-6.5F, -18.0F, -3.8F, 13.0F, 4.0F, 12.0F)
                .texOffs(24, 226).addBox(-4.5F, -20.0F, 0.5F, 9.0F, 3.0F, 9.0F)
                .texOffs(44, 238).addBox(-9.0F, -13.0F, -11.1F, 18.0F, 5.0F, 4.0F)
                .texOffs(216, 223).addBox(-6.0F, -8.85F, -9.6F, 12.0F, 11.0F, 3.0F)
                .texOffs(116, 186).addBox(-9.15F, -9.25F, -11.5F, 4.0F, 14.0F, 5.0F)
                .texOffs(162, 238).addBox(-8.0F, -1.0F, -13.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(116, 186).addBox(5.15F, -9.25F, -11.5F, 4.0F, 14.0F, 5.0F)
                .texOffs(162, 238).addBox(6.0F, -1.0F, -13.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -30.0F, -5.0F, 0.07F, 0.0F, 0.0F));
        head.addOrReplaceChild("burning", CubeListBuilder.create()
                .texOffs(146, 223).addBox(-8.0F, -24.8F, -1.0F, 4.0F, 10.0F, 4.0F)
                .texOffs(134, 186).addBox(-5.0F, -29.65F, 2.0F, 4.0F, 15.0F, 4.0F)
                .texOffs(200, 222).addBox(-2.0F, -25.5F, -2.0F, 4.0F, 11.0F, 4.0F)
                .texOffs(226, 161).addBox(1.0F, -33.35F, 3.0F, 4.0F, 19.0F, 4.0F)
                .texOffs(60, 226).addBox(4.0F, -22.2F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("thighLeft", CubeListBuilder.create()
                .texOffs(64, 106).addBox(-5.5F, -2.0F, -6.0F, 11.0F, 17.0F, 12.0F),
                PartPose.offsetAndRotation(7.0F, -9.0F, 0.0F, -0.364F, 0.0F, -0.107F));
        root.addOrReplaceChild("shinLeft", CubeListBuilder.create()
                .texOffs(212, 134).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 17.0F, 10.0F)
                .texOffs(116, 205).addBox(-6.0F, -3.2F, -6.0F, 12.0F, 6.0F, 12.0F),
                PartPose.offsetAndRotation(8.5F, 5.0F, -5.362F, 0.366F, 0.0F, 0.036F));
        root.addOrReplaceChild("footLeft", CubeListBuilder.create()
                .texOffs(0, 186).addBox(-5.5F, -3.0F, -10.0F, 11.0F, 8.0F, 16.0F)
                .texOffs(150, 186).addBox(-6.0F, 3.1F, -10.5F, 12.0F, 2.0F, 17.0F),
                PartPose.offsetAndRotation(8.0F, 19.0F, 0.0F, 0.0F, -0.157F, 0.0F));
        root.addOrReplaceChild("armLeft", CubeListBuilder.create()
                .texOffs(158, 73).addBox(-5.5F, -4.0F, -6.0F, 11.0F, 21.0F, 12.0F)
                .texOffs(86, 161).addBox(-7.0F, -6.0F, -7.5F, 14.0F, 10.0F, 15.0F)
                .texOffs(164, 205).addBox(-6.5F, 3.0F, -7.0F, 13.0F, 3.0F, 14.0F),
                PartPose.offsetAndRotation(16.0F, -32.705F, -3.754F, -0.151F, 0.0F, 0.157F));
        root.addOrReplaceChild("foreLeft", CubeListBuilder.create()
                .texOffs(204, 73).addBox(-5.0F, -3.0F, -5.5F, 10.0F, 20.0F, 11.0F)
                .texOffs(54, 186).addBox(-6.0F, 6.0F, -6.5F, 12.0F, 10.0F, 13.0F)
                .texOffs(54, 209).addBox(-6.5F, 12.0F, -7.0F, 13.0F, 3.0F, 14.0F),
                PartPose.offsetAndRotation(13.371F, -16.104F, -6.304F, -0.638F, 0.0F, 1.233F));
        PartDefinition handLeft = root.addOrReplaceChild("handLeft", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.483F, -11.581F, -16.426F, -0.55850536F, 1.0821041F, 0.0F));
        PartDefinition palmLeft = handLeft.addOrReplaceChild("palmLeft", CubeListBuilder.create()
                .texOffs(164, 222).addBox(-5.0F, -4.0F, -4.0F, 10.0F, 8.0F, 8.0F)
                .texOffs(76, 226).addBox(2.0F, -2.0F, -5.5F, 4.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        palmLeft.addOrReplaceChild("digitsLeft", CubeListBuilder.create()
                .texOffs(88, 238).addBox(-4.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(88, 238).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(88, 238).addBox(1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -3.0F, 0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("thighRight", CubeListBuilder.create()
                .texOffs(64, 106).addBox(-5.5F, -2.0F, -6.0F, 11.0F, 17.0F, 12.0F),
                PartPose.offsetAndRotation(-7.0F, -9.0F, 0.0F, -0.364F, 0.0F, 0.107F));
        root.addOrReplaceChild("shinRight", CubeListBuilder.create()
                .texOffs(212, 134).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 17.0F, 10.0F)
                .texOffs(116, 205).addBox(-6.0F, -3.2F, -6.0F, 12.0F, 6.0F, 12.0F),
                PartPose.offsetAndRotation(-8.5F, 5.0F, -5.362F, 0.366F, 0.0F, -0.036F));
        root.addOrReplaceChild("footRight", CubeListBuilder.create()
                .texOffs(0, 186).addBox(-5.5F, -3.0F, -10.0F, 11.0F, 8.0F, 16.0F)
                .texOffs(150, 186).addBox(-6.0F, 3.1F, -10.5F, 12.0F, 2.0F, 17.0F),
                PartPose.offsetAndRotation(-8.0F, 19.0F, 0.0F, 0.0F, 0.157F, 0.0F));
        root.addOrReplaceChild("armRight", CubeListBuilder.create()
                .texOffs(158, 73).addBox(-5.5F, -4.0F, -6.0F, 11.0F, 21.0F, 12.0F)
                .texOffs(86, 161).addBox(-7.0F, -6.0F, -7.5F, 14.0F, 10.0F, 15.0F)
                .texOffs(164, 205).addBox(-6.5F, 3.0F, -7.0F, 13.0F, 3.0F, 14.0F),
                PartPose.offsetAndRotation(-16.0F, -32.705F, -3.754F, -0.264F, 0.0F, 0.224F));
        root.addOrReplaceChild("foreRight", CubeListBuilder.create()
                .texOffs(204, 73).addBox(-5.0F, -3.0F, -5.5F, 10.0F, 20.0F, 11.0F)
                .texOffs(54, 186).addBox(-6.0F, 6.0F, -6.5F, 12.0F, 10.0F, 13.0F)
                .texOffs(54, 209).addBox(-6.5F, 12.0F, -7.0F, 13.0F, 3.0F, 14.0F),
                PartPose.offsetAndRotation(-19.644F, -16.703F, -8.19F, -0.948F, 0.0F, -1.805F));
        PartDefinition handRight = root.addOrReplaceChild("handRight", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-10.0F, -19.0F, -22.0F, -0.55850536F, 1.0821041F, 0.0F));
        PartDefinition palmRight = handRight.addOrReplaceChild("palmRight", CubeListBuilder.create()
                .texOffs(164, 222).addBox(-5.0F, -4.0F, -4.0F, 10.0F, 8.0F, 8.0F)
                .texOffs(76, 226).addBox(-6.0F, -2.0F, -5.5F, 4.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        palmRight.addOrReplaceChild("digitsRight", CubeListBuilder.create()
                .texOffs(88, 238).addBox(-4.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(88, 238).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(88, 238).addBox(1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -3.0F, 0.0F, 0.0F, 0.0F));
        // Pitch and yaw follow the fist. Roll around the shaft turns the blade and palm together.
        PartDefinition haft = root.addOrReplaceChild("haft", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-10.0F, -19.0F, -22.0F, -0.55850536F, 1.0821041F, 0.0F));
        PartDefinition axe = haft.addOrReplaceChild("axe", greatAxe(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        axe.addOrReplaceChild("edge", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-2.0F, 18.1F, -56.5F, 4.0F, 3.0F, 35.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        // BLOOD draws this strip out of the steel independently of the combat edge.
        axe.addOrReplaceChild("kindle", CubeListBuilder.create()
                .texOffs(0, 105).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 30.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, -54.0F, 0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("laid", greatAxe(),
                PartPose.offsetAndRotation(-29.0F, 18.4F, 9.0F, 0.0F, 3.1415927F, 1.5707964F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static CubeListBuilder greatAxe() {
        return CubeListBuilder.create()
                .texOffs(0, 38).addBox(-2.0F, -2.0F, -39.0F, 4.0F, 4.0F, 30.0F)
                .texOffs(0, 38).addBox(-2.0F, -2.0F, -9.0F, 4.0F, 4.0F, 30.0F)
                .texOffs(236, 237).addBox(-3.0F, -3.0F, 18.0F, 6.0F, 6.0F, 4.0F)
                .texOffs(236, 237).addBox(-3.0F, -3.0F, -27.0F, 6.0F, 6.0F, 4.0F)
                .texOffs(144, 161).addBox(-5.0F, -6.0F, -42.0F, 10.0F, 13.0F, 12.0F)
                .texOffs(108, 223).addBox(-5.5F, -4.0F, -40.0F, 11.0F, 8.0F, 8.0F)
                .texOffs(200, 237).addBox(-6.0F, -3.0F, -39.0F, 12.0F, 6.0F, 6.0F)
                .texOffs(188, 161).addBox(-3.5F, -3.1F, -49.0F, 7.0F, 13.0F, 12.0F)
                .texOffs(110, 106).addBox(-2.5F, 5.0F, -45.2F, 5.0F, 10.0F, 18.0F)
                .texOffs(218, 206).addBox(-2.0F, 9.0F, -53.0F, 4.0F, 7.0F, 10.0F)
                .texOffs(0, 0).addBox(-1.5F, 12.0F, -55.0F, 3.0F, 6.0F, 32.0F)
                .texOffs(148, 37).addBox(-1.0F, 18.0F, -56.0F, 2.0F, 2.0F, 34.0F);
    }
}
