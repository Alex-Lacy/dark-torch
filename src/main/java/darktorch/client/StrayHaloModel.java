package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class StrayHaloModel extends EntityModel<LivingEntityRenderState> {
    public StrayHaloModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition ring = root.addOrReplaceChild("ring", CubeListBuilder.create(),
                PartPose.offset(0F, 23.42F, 0F));

        PartDefinition arc0 = ring.addOrReplaceChild("arc0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition leg0 = arc0.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(10, 0).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle0 = leg0.addOrReplaceChild("ankle0", CubeListBuilder.create()
                .texOffs(14, 0).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc1 = ring.addOrReplaceChild("arc1", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.045F, 0F, 0F, 0.628319F, 0F));

        PartDefinition leg1 = arc1.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle1 = leg1.addOrReplaceChild("ankle1", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc2 = ring.addOrReplaceChild("arc2", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.25664F, 0F));

        PartDefinition leg2 = arc2.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle2 = leg2.addOrReplaceChild("ankle2", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc3 = ring.addOrReplaceChild("arc3", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.045F, 0F, 0F, 1.88496F, 0F));

        PartDefinition leg3 = arc3.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle3 = leg3.addOrReplaceChild("ankle3", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc4 = ring.addOrReplaceChild("arc4", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.51327F, 0F));

        PartDefinition leg4 = arc4.addOrReplaceChild("leg4", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle4 = leg4.addOrReplaceChild("ankle4", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc5 = ring.addOrReplaceChild("arc5", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.045F, 0F, 0F, 3.14159F, 0F));

        PartDefinition leg5 = arc5.addOrReplaceChild("leg5", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle5 = leg5.addOrReplaceChild("ankle5", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc6 = ring.addOrReplaceChild("arc6", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.76991F, 0F));

        PartDefinition leg6 = arc6.addOrReplaceChild("leg6", CubeListBuilder.create()
                .texOffs(118, 0).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle6 = leg6.addOrReplaceChild("ankle6", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc7 = ring.addOrReplaceChild("arc7", CubeListBuilder.create()
                .texOffs(0, 4).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.045F, 0F, 0F, 4.39823F, 0F));

        PartDefinition leg7 = arc7.addOrReplaceChild("leg7", CubeListBuilder.create()
                .texOffs(10, 4).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle7 = leg7.addOrReplaceChild("ankle7", CubeListBuilder.create()
                .texOffs(14, 4).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc8 = ring.addOrReplaceChild("arc8", CubeListBuilder.create()
                .texOffs(18, 4).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.02655F, 0F));

        PartDefinition leg8 = arc8.addOrReplaceChild("leg8", CubeListBuilder.create()
                .texOffs(28, 4).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle8 = leg8.addOrReplaceChild("ankle8", CubeListBuilder.create()
                .texOffs(32, 4).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        PartDefinition arc9 = ring.addOrReplaceChild("arc9", CubeListBuilder.create()
                .texOffs(36, 4).addBox(-2F, -0.5F, 4.32F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0.045F, 0F, 0F, 5.65487F, 0F));

        PartDefinition leg9 = arc9.addOrReplaceChild("leg9", CubeListBuilder.create()
                .texOffs(46, 4).addBox(-0.5F, -0.24F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.24F)),
                PartPose.offsetAndRotation(0F, 0.23F, 4.82F, -0.244346F, 0F, 1.5708F));

        PartDefinition ankle9 = leg9.addOrReplaceChild("ankle9", CubeListBuilder.create()
                .texOffs(50, 4).addBox(-0.5F, -0.22F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, -0.436332F, 0F, 0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
