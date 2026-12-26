// Written by tools/sculpt.py from tools/creatures/amanuensis.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Thin, quick, and inked to the second knuckle. */
public class AmanuensisRightModel extends EntityModel<LivingEntityRenderState> {
    public AmanuensisRightModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hand = root.addOrReplaceChild("hand",
                CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-8F, -3F, -19F, 17F, 6F, 15F)
                        .texOffs(0, 38).addBox(-6F, -3.4F, -6F, 13F, 6F, 12F)
                        .texOffs(0, 73).addBox(-7F, 1.6F, -17F, 14F, 2F, 12F),
                PartPose.offsetAndRotation(-4F, -4F, 31F, 0.38397F, 0F, 0F));
        hand.addOrReplaceChild("cuff",
                CubeListBuilder.create()
                        .texOffs(50, 38).addBox(-8F, -5F, 0F, 17F, 10F, 7F)
                        .texOffs(24, 87).addBox(-8F, -5F, 6F, 5F, 4F, 6F)
                        .texOffs(62, 108).addBox(-2F, -5F, 6F, 6F, 3F, 3F)
                        .texOffs(98, 38).addBox(5F, -5F, 6F, 4F, 6F, 8F)
                        .texOffs(46, 99).addBox(-8F, 0F, 6F, 3F, 5F, 3F)
                        .texOffs(0, 99).addBox(-4F, 3F, 6F, 7F, 2F, 7F)
                        .texOffs(44, 108).addBox(4F, 2F, 6F, 5F, 3F, 4F)
                        .texOffs(58, 99).addBox(-6.5F, -3.5F, 6.4F, 14F, 7F, 1F),
                PartPose.offset(0F, 0F, 4F));
        PartDefinition index = hand.addOrReplaceChild("index",
                CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-2F, -2F, -10F, 4F, 4F, 12F)
                        .texOffs(88, 99).addBox(-2.3F, -2.4F, -2F, 5F, 4F, 4F),
                PartPose.offset(5.6F, -0.6F, -18F));
        PartDefinition indexB = index.addOrReplaceChild("index_b",
                CubeListBuilder.create()
                        .texOffs(80, 73).addBox(-1.7F, -1.7F, -8F, 3F, 3F, 9F),
                PartPose.offset(0F, 0F, -10F));
        indexB.addOrReplaceChild("index_c",
                CubeListBuilder.create()
                        .texOffs(46, 87).addBox(-1.5F, -1.5F, -6F, 3F, 3F, 7F)
                        .texOffs(106, 108).addBox(-1F, -1.9F, -6.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, -8F));
        PartDefinition middle = hand.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(0, 56).addBox(-2F, -2F, -11F, 4F, 4F, 13F)
                        .texOffs(106, 99).addBox(-2.3F, -2.4F, -2F, 5F, 4F, 4F),
                PartPose.offset(1.2F, -0.6F, -18F));
        PartDefinition middleB = middle.addOrReplaceChild("middle_b",
                CubeListBuilder.create()
                        .texOffs(104, 73).addBox(-1.7F, -1.7F, -8F, 3F, 3F, 9F),
                PartPose.offset(0F, 0F, -11F));
        middleB.addOrReplaceChild("middle_c",
                CubeListBuilder.create()
                        .texOffs(66, 87).addBox(-1.5F, -1.5F, -6F, 3F, 3F, 7F)
                        .texOffs(116, 108).addBox(-1F, -1.9F, -6.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, -8F));
        PartDefinition ring = hand.addOrReplaceChild("ring",
                CubeListBuilder.create()
                        .texOffs(34, 56).addBox(-2F, -2F, -10F, 4F, 4F, 12F)
                        .texOffs(0, 108).addBox(-2.3F, -2.4F, -2F, 5F, 4F, 4F),
                PartPose.offset(-3.2F, -0.6F, -18F));
        PartDefinition ringB = ring.addOrReplaceChild("ring_b",
                CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-1.7F, -1.7F, -8F, 3F, 3F, 9F),
                PartPose.offset(0F, 0F, -10F));
        ringB.addOrReplaceChild("ring_c",
                CubeListBuilder.create()
                        .texOffs(86, 87).addBox(-1.5F, -1.5F, -6F, 3F, 3F, 7F)
                        .texOffs(0, 116).addBox(-1F, -1.9F, -6.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, -8F));
        PartDefinition little = hand.addOrReplaceChild("little",
                CubeListBuilder.create()
                        .texOffs(98, 56).addBox(-2F, -2F, -8F, 4F, 4F, 10F)
                        .texOffs(18, 108).addBox(-2.3F, -2.4F, -2F, 5F, 4F, 4F),
                PartPose.offset(-7F, -0.6F, -18F));
        PartDefinition littleB = little.addOrReplaceChild("little_b",
                CubeListBuilder.create()
                        .texOffs(106, 87).addBox(-1.7F, -1.7F, -6F, 3F, 3F, 7F),
                PartPose.offset(0F, 0F, -8F));
        littleB.addOrReplaceChild("little_c",
                CubeListBuilder.create()
                        .texOffs(28, 99).addBox(-1.5F, -1.5F, -5F, 3F, 3F, 6F)
                        .texOffs(10, 116).addBox(-1F, -1.9F, -5.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, -6F));
        PartDefinition thumb = hand.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(66, 56).addBox(-2.4F, -2F, -9F, 5F, 4F, 11F),
                PartPose.offsetAndRotation(8F, 1F, -5F, 0.24435F, -0.17453F, 0F));
        thumb.addOrReplaceChild("thumb_b",
                CubeListBuilder.create()
                        .texOffs(52, 73).addBox(-2F, -1.8F, -9F, 4F, 4F, 10F)
                        .texOffs(80, 108).addBox(-1.4F, -2.3F, -9.4F, 3F, 1F, 4F),
                PartPose.offset(0F, 0F, -9F));
        hand.addOrReplaceChild("pen",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.9F, -30F, -0.9F, 2F, 36F, 2F)
                        .texOffs(94, 108).addBox(-1.5F, 0.6F, -1.5F, 3F, 2F, 3F)
                        .texOffs(36, 108).addBox(-1.1F, 2.4F, -1.1F, 2F, 6F, 2F)
                        .texOffs(122, 38).addBox(-0.6F, 8.6F, -0.6F, 1F, 3F, 1F)
                        .texOffs(8, 0).addBox(-0.5F, -40F, 0.4F, 1F, 25F, 6F)
                        .texOffs(22, 0).addBox(-0.5F, -37F, -4F, 1F, 19F, 4F),
                PartPose.offsetAndRotation(4F, 7.1743F, -30.2934F, -0.89012F, -0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
