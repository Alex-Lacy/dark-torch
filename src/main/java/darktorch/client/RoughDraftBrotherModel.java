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
public class RoughDraftBrotherModel extends EntityModel<LivingEntityRenderState> {
    public RoughDraftBrotherModel(ModelPart root) {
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
                        .texOffs(168, 29).addBox(-8.8F, -5F, -5.2F, 18F, 7F, 10F),
                PartPose.offset(0F, -23F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-11F, -26F, -6.5F, 22F, 16F, 13F)
                        .texOffs(180, 0).addBox(-9.24F, -10.4F, -5.85F, 18F, 11F, 12F)
                        .texOffs(184, 50).addBox(-6.6F, -20.8F, -8F, 8F, 9F, 2F),
                PartPose.offset(0F, -4F, 0F));
        torso.addOrReplaceChild("lath",
                CubeListBuilder.create()
                        .texOffs(246, 50).addBox(-7.48F, -3F, -1F, 2F, 6F, 2F)
                        .texOffs(240, 0).addBox(4.4F, -5F, 1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, -26F, 0F, 0F, 0F, 0.069813F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(126, 0).addBox(-7F, -13F, -7F, 14F, 13F, 13F)
                        .texOffs(204, 50).addBox(-8F, -6F, -8F, 16F, 6F, 5F),
                PartPose.offset(0F, -26F, -1.56F));
        PartDefinition rack = head.addOrReplaceChild("rack",
                CubeListBuilder.create()
                        .texOffs(206, 66).addBox(-10.5F, 3.8F, -2F, 21F, 1F, 2F)
                        .texOffs(0, 76).addBox(-10.5F, -4.8F, -1.5F, 21F, 1F, 2F)
                        .texOffs(18, 66).addBox(-10F, -4F, -0.2F, 20F, 8F, 1F)
                        .texOffs(248, 0).addBox(-3.75F, -4F, -1.5F, 1F, 8F, 1F)
                        .texOffs(252, 0).addBox(2.75F, -4F, -1.5F, 1F, 8F, 1F),
                PartPose.offset(0F, -11.5F, -7.5F));
        rack.addOrReplaceChild("tile_aleph",
                CubeListBuilder.create()
                        .texOffs(60, 66).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(6.5F, 0F, 0F));
        rack.addOrReplaceChild("tile_bet",
                CubeListBuilder.create()
                        .texOffs(74, 66).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_shin",
                CubeListBuilder.create()
                        .texOffs(88, 66).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_chet",
                CubeListBuilder.create()
                        .texOffs(102, 66).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_mem",
                CubeListBuilder.create()
                        .texOffs(116, 66).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_nun",
                CubeListBuilder.create()
                        .texOffs(130, 66).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(-6.5F, 0F, 4F));
        rack.addOrReplaceChild("tile_tav",
                CubeListBuilder.create()
                        .texOffs(144, 66).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(-6.5F, 0F, 4F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-4F, -1F, -4F, 8F, 13F, 8F),
                PartPose.offset(5.28F, -23F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(112, 29).addBox(-3.5F, 0F, -3.5F, 7F, 12F, 7F)
                        .texOffs(72, 50).addBox(-4.5F, 8.5F, -6.5F, 9F, 3F, 11F),
                PartPose.offset(0F, 11.5F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(70, 0).addBox(-3.5F, -3.5F, -3.5F, 7F, 22F, 7F)
                        .texOffs(0, 50).addBox(-4.5F, -4.5F, -4.5F, 9F, 7F, 9F),
                PartPose.offsetAndRotation(13.45F, -22.5F, 0F, 0F, 0F, -0.069813F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(32, 29).addBox(-3F, 0F, -3F, 6F, 15F, 6F)
                        .texOffs(224, 29).addBox(-4F, 13.12F, -4F, 8F, 5F, 8F)
                        .texOffs(174, 66).addBox(-3.5F, 18.12F, -3.5F, 2F, 4F, 2F)
                        .texOffs(182, 66).addBox(1.5F, 18.12F, -3.5F, 2F, 4F, 2F)
                        .texOffs(158, 66).addBox(-1F, 18.12F, -4F, 2F, 5F, 2F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(56, 29).addBox(-4F, -1F, -4F, 8F, 13F, 8F),
                PartPose.offset(-5.28F, -23F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(140, 29).addBox(-3.5F, 0F, -3.5F, 7F, 12F, 7F)
                        .texOffs(112, 50).addBox(-4.5F, 8.5F, -6.5F, 9F, 3F, 11F),
                PartPose.offset(0F, 11.5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-3.5F, -3.5F, -3.5F, 7F, 22F, 7F)
                        .texOffs(36, 50).addBox(-4.5F, -4.5F, -4.5F, 9F, 7F, 9F),
                PartPose.offsetAndRotation(-13.45F, -22.5F, 0F, 0F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(88, 29).addBox(-3F, 0F, -3F, 6F, 15F, 6F)
                        .texOffs(152, 50).addBox(-4F, 13.12F, -4F, 8F, 5F, 8F)
                        .texOffs(190, 66).addBox(-3.5F, 18.12F, -3.5F, 2F, 4F, 2F)
                        .texOffs(198, 66).addBox(1.5F, 18.12F, -3.5F, 2F, 4F, 2F)
                        .texOffs(166, 66).addBox(-1F, 18.12F, -4F, 2F, 5F, 2F),
                PartPose.offset(0F, 18F, 0F));
        foreRight.addOrReplaceChild("held",
                CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-3.5F, -3.8F, -0.8F, 7F, 8F, 2F),
                PartPose.offset(0F, 24.12F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
