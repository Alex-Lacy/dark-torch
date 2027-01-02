package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FurrowerModel extends EntityModel<LivingEntityRenderState> {
    public FurrowerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition heap = root.addOrReplaceChild("heap", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -2.0F, -9.5F, 12.0F, 2.0F, 19.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        heap.addOrReplaceChild("ridge0", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-5.5F, -1.5F, -4.5F, 11.0F, 3.0F, 9.0F),
                PartPose.offset(0.0F, -2.5F, -4.0F));
        heap.addOrReplaceChild("ridge1", CubeListBuilder.create()
                .texOffs(40, 21).addBox(-5.0F, -1.5F, -4.5F, 10.0F, 3.0F, 9.0F),
                PartPose.offset(0.4F, -2.2F, 4.0F));
        heap.addOrReplaceChild("ridge2", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-4.0F, -1.5F, -5.0F, 8.0F, 3.0F, 10.0F),
                PartPose.offset(-0.48F, -4.5F, 0.0F));
        heap.addOrReplaceChild("ridge3", CubeListBuilder.create()
                .texOffs(0, 33).addBox(-2.5F, -1.5F, -3.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offset(4.0F, -1.0F, 2.0F));
        heap.addOrReplaceChild("ridge4", CubeListBuilder.create()
                .texOffs(22, 33).addBox(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offset(-4.0F, -1.0F, -1.85F));
        heap.addOrReplaceChild("clod0", CubeListBuilder.create()
                .texOffs(80, 33).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-3.0F, -3.25F, -6.0F));
        heap.addOrReplaceChild("clod1", CubeListBuilder.create()
                .texOffs(88, 33).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, -3.25F, -3.0F, 0.20944F, 0.331613F, 0.139626F));
        heap.addOrReplaceChild("clod2", CubeListBuilder.create()
                .texOffs(96, 33).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, -3.25F, 0.0F, 0.418879F, 0.663225F, 0.279253F));
        heap.addOrReplaceChild("clod3", CubeListBuilder.create()
                .texOffs(104, 33).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(3.0F, -3.25F, 3.0F, 0.628319F, 0.994838F, 0.418879F));
        heap.addOrReplaceChild("clod4", CubeListBuilder.create()
                .texOffs(112, 33).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, -3.25F, 6.0F, 0.837758F, 1.32645F, 0.558505F));
        PartDefinition mole = heap.addOrReplaceChild("mole", CubeListBuilder.create()
                .texOffs(78, 21).addBox(-3.0F, -2.0F, -3.5F, 6.0F, 4.0F, 6.0F)
                .texOffs(60, 33).addBox(-2.0F, -1.2F, -4.6F, 4.0F, 3.0F, 2.0F)
                .texOffs(6, 42).addBox(-1.5F, -0.6F, -5.0F, 3.0F, 2.0F, 1.0F)
                .texOffs(46, 42).addBox(1.88F, -1.1F, -3.72F, 1.0F, 1.0F, 1.0F)
                .texOffs(50, 42).addBox(-2.88F, -1.1F, -3.72F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, -1.86F, -2.7F));
        mole.addOrReplaceChild("ray0", CubeListBuilder.create()
                .texOffs(14, 42).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.33F, -4.95F, 0.558505F, 0.0F, 0.0F));
        mole.addOrReplaceChild("ray1", CubeListBuilder.create()
                .texOffs(18, 42).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.777817F, -0.130833F, -4.95F, 0.558505F, 0.0F, 0.785398F));
        mole.addOrReplaceChild("ray2", CubeListBuilder.create()
                .texOffs(22, 42).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.1F, 0.35F, -4.95F, 0.558505F, 0.0F, 1.570796F));
        mole.addOrReplaceChild("ray3", CubeListBuilder.create()
                .texOffs(26, 42).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.777817F, 0.830833F, -4.95F, 0.558505F, 0.0F, 2.356194F));
        mole.addOrReplaceChild("ray4", CubeListBuilder.create()
                .texOffs(30, 42).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.03F, -4.95F, 0.558505F, 0.0F, 3.141593F));
        mole.addOrReplaceChild("ray5", CubeListBuilder.create()
                .texOffs(34, 42).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-0.777817F, 0.830833F, -4.95F, 0.558505F, 0.0F, 3.926991F));
        mole.addOrReplaceChild("ray6", CubeListBuilder.create()
                .texOffs(38, 42).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.1F, 0.35F, -4.95F, 0.558505F, 0.0F, 4.712389F));
        mole.addOrReplaceChild("ray7", CubeListBuilder.create()
                .texOffs(42, 42).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-0.777817F, -0.130833F, -4.95F, 0.558505F, 0.0F, 5.497787F));
        PartDefinition forearm = heap.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(102, 21).addBox(-2.0F, -6.0F, -1.5F, 4.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(1.0F, -1.72F, 6.2F, 1.570796F, 0.0F, 0.0F));
        PartDefinition palm = forearm.addOrReplaceChild("palm", CubeListBuilder.create()
                .texOffs(42, 33).addBox(-2.5F, -5.0F, -1.0F, 5.0F, 5.0F, 2.0F),
                PartPose.offset(0.0F, -5.0F, 0.0F));
        palm.addOrReplaceChild("finger0", CubeListBuilder.create()
                .texOffs(72, 33).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.8F, -4.9F, 0.0F, 0.0F, 0.0F, -0.18326F));
        palm.addOrReplaceChild("finger1", CubeListBuilder.create()
                .texOffs(56, 33).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-0.6F, -4.9F, 0.0F, 0.0F, 0.0F, -0.061087F));
        palm.addOrReplaceChild("finger2", CubeListBuilder.create()
                .texOffs(76, 33).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.6F, -4.9F, 0.0F, 0.0F, 0.0F, 0.061087F));
        palm.addOrReplaceChild("finger3", CubeListBuilder.create()
                .texOffs(120, 33).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(1.8F, -4.9F, 0.0F, 0.0F, 0.0F, 0.18326F));
        palm.addOrReplaceChild("thumb", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-1.0F, -3.0F, -0.55F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, -1.7F, 0.0F, -0.20944F, 0.0F, -0.820305F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
