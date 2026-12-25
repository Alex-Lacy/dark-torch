// Written by tools/sculpt.py from tools/creatures/rough_draft.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A golem still being written. */
public class RoughDraftStoneModel extends EntityModel<LivingEntityRenderState> {
    public RoughDraftStoneModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hips = body.addOrReplaceChild("hips",
                CubeListBuilder.create()
                        .texOffs(96, 46).addBox(-13.6F, -5F, -10F, 27F, 7F, 20F),
                PartPose.offset(0F, -17F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-17F, -34F, -12.5F, 34F, 21F, 25F)
                        .texOffs(118, 0).addBox(-14.28F, -13.6F, -11.25F, 29F, 14F, 22F)
                        .texOffs(220, 0).addBox(-10.2F, -27.2F, -14F, 12F, 12F, 2F),
                PartPose.offset(0F, -4F, 0F));
        torso.addOrReplaceChild("lath",
                CubeListBuilder.create()
                        .texOffs(70, 147).addBox(-11.56F, -3F, -1F, 2F, 6F, 2F)
                        .texOffs(248, 0).addBox(6.8F, -5F, 1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, -34F, 0F, 0F, 0F, 0.069813F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(190, 46).addBox(-7F, -13F, -7F, 14F, 13F, 13F)
                        .texOffs(208, 105).addBox(-8F, -6F, -8F, 16F, 6F, 5F),
                PartPose.offset(0F, -31F, -3F));
        PartDefinition rack = head.addOrReplaceChild("rack",
                CubeListBuilder.create()
                        .texOffs(126, 147).addBox(-10.5F, 3.8F, -2F, 21F, 1F, 2F)
                        .texOffs(172, 147).addBox(-10.5F, -4.8F, -1.5F, 21F, 1F, 2F)
                        .texOffs(182, 128).addBox(-10F, -4F, -0.2F, 20F, 8F, 1F)
                        .texOffs(244, 46).addBox(-3.75F, -4F, -1.5F, 1F, 8F, 1F)
                        .texOffs(248, 46).addBox(2.75F, -4F, -1.5F, 1F, 8F, 1F),
                PartPose.offset(0F, -11.5F, -7.5F));
        rack.addOrReplaceChild("tile_aleph",
                CubeListBuilder.create()
                        .texOffs(224, 128).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(6.5F, 0F, 0F));
        rack.addOrReplaceChild("tile_bet",
                CubeListBuilder.create()
                        .texOffs(238, 128).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_shin",
                CubeListBuilder.create()
                        .texOffs(0, 147).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_chet",
                CubeListBuilder.create()
                        .texOffs(14, 147).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_mem",
                CubeListBuilder.create()
                        .texOffs(28, 147).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_nun",
                CubeListBuilder.create()
                        .texOffs(42, 147).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(-6.5F, 0F, 4F));
        rack.addOrReplaceChild("tile_tav",
                CubeListBuilder.create()
                        .texOffs(56, 147).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(-6.5F, 0F, 4F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(200, 79).addBox(-6.5F, -1F, -6.5F, 13F, 10F, 13F),
                PartPose.offset(8.16F, -17F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(52, 105).addBox(-6F, 0F, -6F, 12F, 8F, 12F)
                        .texOffs(148, 105).addBox(-7F, 5.5F, -9F, 14F, 3F, 16F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-6F, -6F, -6F, 12F, 21F, 12F)
                        .texOffs(0, 79).addBox(-7F, -7F, -7F, 14F, 12F, 14F),
                PartPose.offsetAndRotation(21.2F, -28F, 0F, 0F, 0F, -0.069813F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(112, 79).addBox(-5.5F, 0F, -5.5F, 11F, 13F, 11F)
                        .texOffs(60, 128).addBox(-6.5F, 10.6F, -6.5F, 13F, 5F, 13F)
                        .texOffs(94, 147).addBox(-6F, 15.6F, -6F, 2F, 4F, 2F)
                        .texOffs(102, 147).addBox(4F, 15.6F, -6F, 2F, 4F, 2F)
                        .texOffs(78, 147).addBox(-1F, 15.6F, -6.5F, 2F, 5F, 2F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-6.5F, -1F, -6.5F, 13F, 10F, 13F),
                PartPose.offset(-8.16F, -17F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(100, 105).addBox(-6F, 0F, -6F, 12F, 8F, 12F)
                        .texOffs(0, 128).addBox(-7F, 5.5F, -9F, 14F, 3F, 16F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(48, 46).addBox(-6F, -6F, -6F, 12F, 21F, 12F)
                        .texOffs(56, 79).addBox(-7F, -7F, -7F, 14F, 12F, 14F),
                PartPose.offsetAndRotation(-21.2F, -28F, 0F, 0F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(156, 79).addBox(-5.5F, 0F, -5.5F, 11F, 13F, 11F)
                        .texOffs(112, 128).addBox(-6.5F, 10.6F, -6.5F, 13F, 5F, 13F)
                        .texOffs(110, 147).addBox(-6F, 15.6F, -6F, 2F, 4F, 2F)
                        .texOffs(118, 147).addBox(4F, 15.6F, -6F, 2F, 4F, 2F)
                        .texOffs(86, 147).addBox(-1F, 15.6F, -6.5F, 2F, 5F, 2F),
                PartPose.offset(0F, 15F, 0F));
        foreRight.addOrReplaceChild("held",
                CubeListBuilder.create()
                        .texOffs(164, 128).addBox(-3.5F, -3.8F, -0.8F, 7F, 8F, 2F),
                PartPose.offset(0F, 21.6F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
