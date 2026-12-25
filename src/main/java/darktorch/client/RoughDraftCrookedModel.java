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
public class RoughDraftCrookedModel extends EntityModel<LivingEntityRenderState> {
    public RoughDraftCrookedModel(ModelPart root) {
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
                        .texOffs(136, 34).addBox(-8F, -5F, -5.2F, 16F, 7F, 10F),
                PartPose.offsetAndRotation(0F, -21F, 0F, 0F, 0F, -0.15708F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-10F, -25F, -6.5F, 20F, 16F, 13F)
                        .texOffs(188, 0).addBox(-8.4F, -10F, -5.85F, 17F, 10F, 12F)
                        .texOffs(204, 54).addBox(-6F, -20F, -8F, 7F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.20944F, 0F, 0F));
        torso.addOrReplaceChild("lath",
                CubeListBuilder.create()
                        .texOffs(168, 69).addBox(-6.8F, -3F, -1F, 2F, 6F, 2F)
                        .texOffs(246, 0).addBox(4F, -5F, 1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, -25F, 0F, 0F, 0F, 0.069813F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-7F, -13F, -7F, 14F, 13F, 13F)
                        .texOffs(0, 69).addBox(-8F, -6F, -8F, 16F, 6F, 5F),
                PartPose.offsetAndRotation(-4F, -23F, -1.56F, -0.20944F, 0F, 0.15708F));
        PartDefinition rack = head.addOrReplaceChild("rack",
                CubeListBuilder.create()
                        .texOffs(0, 80).addBox(-10.5F, 3.8F, -2F, 21F, 1F, 2F)
                        .texOffs(46, 80).addBox(-10.5F, -4.8F, -1.5F, 21F, 1F, 2F)
                        .texOffs(42, 69).addBox(-10F, -4F, -0.2F, 20F, 8F, 1F)
                        .texOffs(248, 34).addBox(-3.75F, -4F, -1.5F, 1F, 8F, 1F)
                        .texOffs(252, 34).addBox(2.75F, -4F, -1.5F, 1F, 8F, 1F),
                PartPose.offset(0F, -11.5F, -7.5F));
        rack.addOrReplaceChild("tile_aleph",
                CubeListBuilder.create()
                        .texOffs(240, 54).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(6.5F, 0F, 0F));
        rack.addOrReplaceChild("tile_bet",
                CubeListBuilder.create()
                        .texOffs(84, 69).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_shin",
                CubeListBuilder.create()
                        .texOffs(98, 69).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_chet",
                CubeListBuilder.create()
                        .texOffs(112, 69).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_mem",
                CubeListBuilder.create()
                        .texOffs(126, 69).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_nun",
                CubeListBuilder.create()
                        .texOffs(140, 69).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(-6.5F, 0F, 4F));
        rack.addOrReplaceChild("tile_tav",
                CubeListBuilder.create()
                        .texOffs(154, 69).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(-6.5F, 0F, 4F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-4F, -1F, -4F, 8F, 12F, 8F),
                PartPose.offset(4.8F, -21F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(188, 34).addBox(-3.5F, 0F, -3.5F, 7F, 10F, 7F)
                        .texOffs(84, 54).addBox(-4.5F, 7.5F, -6.5F, 9F, 3F, 11F),
                PartPose.offset(0F, 10.5F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(32, 34).addBox(-3F, -3F, -3F, 6F, 14F, 6F)
                        .texOffs(124, 54).addBox(-4F, -4F, -4F, 8F, 6F, 8F),
                PartPose.offsetAndRotation(12.1F, -22F, 0F, -0.20944F, 0F, -0.069813F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(156, 54).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F)
                        .texOffs(176, 54).addBox(-3.5F, 6.82F, -3.5F, 7F, 5F, 7F)
                        .texOffs(192, 69).addBox(-3F, 11.82F, -3F, 2F, 4F, 2F)
                        .texOffs(200, 69).addBox(1F, 11.82F, -3F, 2F, 4F, 2F)
                        .texOffs(176, 69).addBox(-1F, 11.82F, -3.5F, 2F, 5F, 2F),
                PartPose.offset(0F, 10.5F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(100, 34).addBox(-4.5F, -1F, -4.5F, 9F, 10F, 9F),
                PartPose.offset(-4.8F, -17F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(216, 34).addBox(-4F, 0F, -4F, 8F, 8F, 8F)
                        .texOffs(0, 54).addBox(-5F, 5.5F, -7F, 10F, 3F, 12F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -4.5F, -4.5F, 9F, 25F, 9F)
                        .texOffs(56, 34).addBox(-5.5F, -5.5F, -5.5F, 11F, 9F, 11F),
                PartPose.offsetAndRotation(-13.15F, -20.5F, 0F, -0.20944F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(156, 0).addBox(-4F, 0F, -4F, 8F, 17F, 8F)
                        .texOffs(44, 54).addBox(-5F, 15.22F, -5F, 10F, 5F, 10F)
                        .texOffs(208, 69).addBox(-4.5F, 20.22F, -4.5F, 2F, 4F, 2F)
                        .texOffs(216, 69).addBox(2.5F, 20.22F, -4.5F, 2F, 4F, 2F)
                        .texOffs(184, 69).addBox(-1F, 20.22F, -5F, 2F, 5F, 2F),
                PartPose.offset(0F, 20.5F, 0F));
        foreRight.addOrReplaceChild("held",
                CubeListBuilder.create()
                        .texOffs(222, 54).addBox(-3.5F, -3.8F, -0.8F, 7F, 8F, 2F),
                PartPose.offset(0F, 26.22F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
