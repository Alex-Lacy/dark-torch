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

/** A hand for leaning on. */
public class AmanuensisLeftModel extends EntityModel<LivingEntityRenderState> {
    public AmanuensisLeftModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hand = root.addOrReplaceChild("hand",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-20F, -6F, -41F, 40F, 12F, 24F)
                        .texOffs(128, 0).addBox(-18F, -7F, -20F, 36F, 13F, 18F)
                        .texOffs(98, 96).addBox(-12F, -6F, -4F, 24F, 11F, 12F)
                        .texOffs(0, 67).addBox(-16F, -8F, -38F, 32F, 3F, 26F),
                PartPose.offset(0F, 14F, 22F));
        hand.addOrReplaceChild("cuff",
                CubeListBuilder.create()
                        .texOffs(0, 120).addBox(-15F, -9F, 0F, 30F, 16F, 6F)
                        .texOffs(0, 142).addBox(-15F, -9F, 5F, 9F, 7F, 6F)
                        .texOffs(38, 155).addBox(-5F, -9F, 5F, 11F, 5F, 3F)
                        .texOffs(220, 67).addBox(7F, -9F, 5F, 8F, 9F, 8F)
                        .texOffs(236, 0).addBox(-15F, -1F, 5F, 6F, 8F, 4F)
                        .texOffs(0, 155).addBox(-7F, 3F, 5F, 12F, 4F, 7F)
                        .texOffs(220, 142).addBox(6F, 1F, 5F, 9F, 6F, 5F)
                        .texOffs(30, 142).addBox(-13F, -7F, 5.4F, 26F, 12F, 1F),
                PartPose.offset(0F, 0F, 7F));
        PartDefinition index = hand.addOrReplaceChild("index",
                CubeListBuilder.create()
                        .texOffs(62, 36).addBox(-4.5F, -4.5F, -17F, 9F, 9F, 21F)
                        .texOffs(84, 142).addBox(-5F, -5.6F, -3F, 10F, 6F, 7F),
                PartPose.offset(-14.5F, -1F, -39F));
        PartDefinition indexB = index.addOrReplaceChild("index_b",
                CubeListBuilder.create()
                        .texOffs(170, 96).addBox(-4.2F, -4.2F, -13F, 8F, 8F, 15F),
                PartPose.offset(0F, 0F, -17F));
        indexB.addOrReplaceChild("index_c",
                CubeListBuilder.create()
                        .texOffs(114, 120).addBox(-3.8F, -3.8F, -10F, 8F, 7F, 12F)
                        .texOffs(66, 155).addBox(-2.6F, -4.6F, -10.6F, 5F, 1F, 6F),
                PartPose.offset(0F, 0F, -13F));
        PartDefinition middle = hand.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-4.5F, -4.5F, -18F, 9F, 9F, 22F)
                        .texOffs(118, 142).addBox(-5F, -5.6F, -3F, 10F, 6F, 7F),
                PartPose.offset(-4.8F, -1F, -39F));
        PartDefinition middleB = middle.addOrReplaceChild("middle_b",
                CubeListBuilder.create()
                        .texOffs(170, 67).addBox(-4.2F, -4.2F, -15F, 8F, 8F, 17F),
                PartPose.offset(0F, 0F, -18F));
        middleB.addOrReplaceChild("middle_c",
                CubeListBuilder.create()
                        .texOffs(72, 120).addBox(-3.8F, -3.8F, -11F, 8F, 7F, 13F)
                        .texOffs(88, 155).addBox(-2.6F, -4.6F, -11.6F, 5F, 1F, 6F),
                PartPose.offset(0F, 0F, -15F));
        PartDefinition ring = hand.addOrReplaceChild("ring",
                CubeListBuilder.create()
                        .texOffs(122, 36).addBox(-4.5F, -4.5F, -17F, 9F, 9F, 21F)
                        .texOffs(152, 142).addBox(-5F, -5.6F, -3F, 10F, 6F, 7F),
                PartPose.offset(4.8F, -1F, -39F));
        PartDefinition ringB = ring.addOrReplaceChild("ring_b",
                CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-4.2F, -4.2F, -14F, 8F, 8F, 16F),
                PartPose.offset(0F, 0F, -17F));
        ringB.addOrReplaceChild("ring_c",
                CubeListBuilder.create()
                        .texOffs(154, 120).addBox(-3.8F, -3.8F, -10F, 8F, 7F, 12F)
                        .texOffs(110, 155).addBox(-2.6F, -4.6F, -10.6F, 5F, 1F, 6F),
                PartPose.offset(0F, 0F, -14F));
        PartDefinition little = hand.addOrReplaceChild("little",
                CubeListBuilder.create()
                        .texOffs(116, 67).addBox(-4.5F, -4.5F, -14F, 9F, 9F, 18F)
                        .texOffs(186, 142).addBox(-5F, -5.6F, -3F, 10F, 6F, 7F),
                PartPose.offset(14.3F, -1F, -39F));
        PartDefinition littleB = little.addOrReplaceChild("little_b",
                CubeListBuilder.create()
                        .texOffs(216, 96).addBox(-4.2F, -4.2F, -10F, 8F, 8F, 12F),
                PartPose.offset(0F, 0F, -14F));
        littleB.addOrReplaceChild("little_c",
                CubeListBuilder.create()
                        .texOffs(194, 120).addBox(-3.8F, -3.8F, -9F, 8F, 7F, 11F)
                        .texOffs(132, 155).addBox(-2.6F, -4.6F, -9.6F, 5F, 1F, 6F),
                PartPose.offset(0F, 0F, -10F));
        PartDefinition thumb = hand.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(182, 36).addBox(-5F, -4.5F, -17F, 10F, 9F, 21F),
                PartPose.offsetAndRotation(-18F, 1F, -12F, 0.069813F, 0.76794F, 0F));
        thumb.addOrReplaceChild("thumb_b",
                CubeListBuilder.create()
                        .texOffs(48, 96).addBox(-4.4F, -4F, -14F, 9F, 8F, 16F)
                        .texOffs(232, 120).addBox(-2.6F, -4.8F, -14.6F, 5F, 1F, 7F),
                PartPose.offsetAndRotation(0F, 0F, -16F, 0F, -0.31416F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
