// Written by tools/sculpt.py from tools/creatures/archive.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Fingers of a man's hand, and wrote upon the plaister of the wall. */
public class WritingHandModel extends EntityModel<LivingEntityRenderState> {
    public WritingHandModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition wrist = body.addOrReplaceChild("wrist",
                CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-2.2F, -4F, -1.4F, 4F, 5F, 3F)
                        .texOffs(40, 14).addBox(-1.8F, 1F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 4F, 0.66323F, 0F, 0F));
        PartDefinition palm = wrist.addOrReplaceChild("palm",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.7F, -7F, -1.4F, 7F, 6F, 3F)
                        .texOffs(0, 9).addBox(-2.8F, -1.4F, -1.4F, 6F, 2F, 3F)
                        .texOffs(50, 0).addBox(-3.3F, -6F, -1.9F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.27925F, 0F, 0F));
        PartDefinition little = palm.addOrReplaceChild("little",
                CubeListBuilder.create()
                        .texOffs(8, 14).addBox(-0.9F, -1.7F, -0.9F, 2F, 2F, 2F),
                PartPose.offset(-2.9F, -6.6F, 0F));
        PartDefinition littleB = little.addOrReplaceChild("little_b",
                CubeListBuilder.create()
                        .texOffs(16, 14).addBox(-0.82F, -1.7F, -0.82F, 2F, 2F, 2F),
                PartPose.offset(0F, -1.7F, 0F));
        PartDefinition littleC = littleB.addOrReplaceChild("little_c",
                CubeListBuilder.create()
                        .texOffs(52, 14).addBox(-0.74F, -1.7F, -0.74F, 1F, 2F, 1F),
                PartPose.offset(0F, -1.7F, 0F));
        littleC.addOrReplaceChild("little_d",
                CubeListBuilder.create()
                        .texOffs(56, 14).addBox(-0.66F, -1.7F, -0.66F, 1F, 2F, 1F)
                        .texOffs(60, 14).addBox(-0.45F, -1.85F, 0.32F, 1F, 1F, 1F),
                PartPose.offset(0F, -1.7F, 0F));
        PartDefinition ring = palm.addOrReplaceChild("ring",
                CubeListBuilder.create()
                        .texOffs(18, 9).addBox(-0.9F, -2.2F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(-1F, -6.6F, 0F));
        PartDefinition ringB = ring.addOrReplaceChild("ring_b",
                CubeListBuilder.create()
                        .texOffs(26, 9).addBox(-0.82F, -2.2F, -0.82F, 2F, 3F, 2F),
                PartPose.offset(0F, -2.2F, 0F));
        PartDefinition ringC = ringB.addOrReplaceChild("ring_c",
                CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-0.74F, -2.2F, -0.74F, 1F, 3F, 1F),
                PartPose.offset(0F, -2.2F, 0F));
        ringC.addOrReplaceChild("ring_d",
                CubeListBuilder.create()
                        .texOffs(58, 9).addBox(-0.66F, -2.2F, -0.66F, 1F, 3F, 1F)
                        .texOffs(0, 19).addBox(-0.45F, -2.35F, 0.32F, 1F, 1F, 1F),
                PartPose.offset(0F, -2.2F, 0F));
        PartDefinition middle = palm.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(34, 9).addBox(-0.9F, -2.5F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(1F, -6.6F, 0F));
        PartDefinition middleB = middle.addOrReplaceChild("middle_b",
                CubeListBuilder.create()
                        .texOffs(42, 9).addBox(-0.82F, -2.5F, -0.82F, 2F, 3F, 2F),
                PartPose.offset(0F, -2.5F, 0F));
        PartDefinition middleC = middleB.addOrReplaceChild("middle_c",
                CubeListBuilder.create()
                        .texOffs(24, 14).addBox(-0.74F, -2.5F, -0.74F, 1F, 3F, 1F),
                PartPose.offset(0F, -2.5F, 0F));
        middleC.addOrReplaceChild("middle_d",
                CubeListBuilder.create()
                        .texOffs(28, 14).addBox(-0.66F, -2.5F, -0.66F, 1F, 3F, 1F)
                        .texOffs(4, 19).addBox(-0.45F, -2.65F, 0.32F, 1F, 1F, 1F),
                PartPose.offset(0F, -2.5F, 0F));
        PartDefinition index = palm.addOrReplaceChild("index",
                CubeListBuilder.create()
                        .texOffs(50, 9).addBox(-0.9F, -2.3F, -0.9F, 2F, 3F, 2F),
                PartPose.offset(2.9F, -6.6F, 0F));
        PartDefinition indexB = index.addOrReplaceChild("index_b",
                CubeListBuilder.create()
                        .texOffs(0, 14).addBox(-0.82F, -2.3F, -0.82F, 2F, 3F, 2F),
                PartPose.offset(0F, -2.3F, 0F));
        PartDefinition indexC = indexB.addOrReplaceChild("index_c",
                CubeListBuilder.create()
                        .texOffs(32, 14).addBox(-0.74F, -2.3F, -0.74F, 1F, 3F, 1F),
                PartPose.offset(0F, -2.3F, 0F));
        indexC.addOrReplaceChild("index_d",
                CubeListBuilder.create()
                        .texOffs(36, 14).addBox(-0.66F, -2.3F, -0.66F, 1F, 3F, 1F),
                PartPose.offset(0F, -2.3F, 0F));
        PartDefinition thumb = palm.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(34, 0).addBox(-1F, -4.4F, -1.1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(2.8F, -1.4F, -0.4F, -0.17453F, 0F, 0.73304F));
        thumb.addOrReplaceChild("thumb_b",
                CubeListBuilder.create()
                        .texOffs(42, 0).addBox(-0.8F, -3.2F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0.1F, -4.2F, 0F, 0F, 0F, -0.34907F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
