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
                        .texOffs(34, 0).addBox(-2.5F, -4F, -1.5F, 5F, 5F, 3F)
                        .texOffs(0, 21).addBox(-2F, 1F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 4F, 0.66323F, 0F, 0F));
        PartDefinition palm = wrist.addOrReplaceChild("palm",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -8F, -1.5F, 8F, 7F, 3F)
                        .texOffs(0, 16).addBox(-3F, -1.4F, -1.5F, 6F, 2F, 3F)
                        .texOffs(50, 0).addBox(-3.5F, -7F, -2F, 3F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.27925F, 0F, 0F));
        PartDefinition little = palm.addOrReplaceChild("little",
                CubeListBuilder.create()
                        .texOffs(56, 10).addBox(-1F, -2F, -1F, 2F, 3F, 2F),
                PartPose.offset(-3.2F, -7.4F, 0F));
        PartDefinition littleB = little.addOrReplaceChild("little_b",
                CubeListBuilder.create()
                        .texOffs(18, 16).addBox(-0.95F, -2F, -0.95F, 2F, 3F, 2F),
                PartPose.offset(0F, -2F, 0F));
        littleB.addOrReplaceChild("little_c",
                CubeListBuilder.create()
                        .texOffs(26, 16).addBox(-0.9F, -2F, -0.9F, 2F, 3F, 2F)
                        .texOffs(58, 0).addBox(-0.4F, -2.2F, 0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition ring = palm.addOrReplaceChild("ring",
                CubeListBuilder.create()
                        .texOffs(0, 10).addBox(-1F, -3F, -1F, 2F, 4F, 2F),
                PartPose.offset(-1.1F, -7.4F, 0F));
        PartDefinition ringB = ring.addOrReplaceChild("ring_b",
                CubeListBuilder.create()
                        .texOffs(8, 10).addBox(-0.95F, -3F, -0.95F, 2F, 4F, 2F),
                PartPose.offset(0F, -3F, 0F));
        ringB.addOrReplaceChild("ring_c",
                CubeListBuilder.create()
                        .texOffs(34, 16).addBox(-0.9F, -2F, -0.9F, 2F, 3F, 2F)
                        .texOffs(58, 16).addBox(-0.4F, -2.2F, 0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition middle = palm.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(16, 10).addBox(-1F, -3F, -1F, 2F, 4F, 2F),
                PartPose.offset(1.1F, -7.4F, 0F));
        PartDefinition middleB = middle.addOrReplaceChild("middle_b",
                CubeListBuilder.create()
                        .texOffs(24, 10).addBox(-0.95F, -3F, -0.95F, 2F, 4F, 2F),
                PartPose.offset(0F, -3F, 0F));
        middleB.addOrReplaceChild("middle_c",
                CubeListBuilder.create()
                        .texOffs(42, 16).addBox(-0.9F, -2F, -0.9F, 2F, 3F, 2F)
                        .texOffs(12, 21).addBox(-0.4F, -2.2F, 0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition index = palm.addOrReplaceChild("index",
                CubeListBuilder.create()
                        .texOffs(32, 10).addBox(-1F, -3F, -1F, 2F, 4F, 2F),
                PartPose.offset(3.2F, -7.4F, 0F));
        PartDefinition indexB = index.addOrReplaceChild("index_b",
                CubeListBuilder.create()
                        .texOffs(40, 10).addBox(-0.95F, -3F, -0.95F, 2F, 4F, 2F),
                PartPose.offset(0F, -3F, 0F));
        indexB.addOrReplaceChild("index_c",
                CubeListBuilder.create()
                        .texOffs(50, 16).addBox(-0.9F, -2F, -0.9F, 2F, 3F, 2F)
                        .texOffs(16, 21).addBox(-0.4F, -2.2F, 0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition thumb = palm.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-1.2F, -5F, -1.3F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(3F, -1.6F, -0.4F, -0.17453F, 0F, 0.73304F));
        thumb.addOrReplaceChild("thumb_b",
                CubeListBuilder.create()
                        .texOffs(48, 10).addBox(-0.9F, -3F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0.2F, -4.6F, 0F, 0F, 0F, -0.34907F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
