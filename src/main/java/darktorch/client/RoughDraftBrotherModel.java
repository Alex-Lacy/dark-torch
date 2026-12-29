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
                        .texOffs(28, 49).addBox(-8.475F, -5.025F, -5.0F, 17.0F, 7.0F, 10.0F),
                PartPose.offset(0F, -23F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, -23.0F, -4.0F, 2.0F, 24.0F, 10.0F)
                        .texOffs(24, 0).addBox(6.0F, -22.975F, -3.975F, 2.0F, 24.0F, 10.0F)
                        .texOffs(48, 0).addBox(-10.0F, -26.0F, -6.025F, 20.0F, 15.0F, 12.0F)
                        .texOffs(48, 27).addBox(-7.975F, -12.025F, -4.5F, 16.0F, 13.0F, 9.0F)
                        .texOffs(98, 27).addBox(-8.5F, -25.0F, -6.975F, 17.0F, 19.0F, 2.0F)
                        .texOffs(186, 69).addBox(-9.5F, -25.975F, -8.0F, 9.0F, 11.0F, 6.0F)
                        .texOffs(216, 69).addBox(0.5F, -26.025F, -7.975F, 9.0F, 11.0F, 6.0F)
                        .texOffs(110, 75).addBox(-8.575F, -13.075F, 2.05F, 5.0F, 12.0F, 4.0F)
                        .texOffs(128, 75).addBox(3.425F, -12.9F, 1.95F, 5.0F, 12.0F, 4.0F)
                        .texOffs(244, 31).addBox(-3.075F, -12.975F, -5.95F, 2.0F, 13.0F, 2.0F)
                        .texOffs(28, 34).addBox(0.925F, -13.025F, -6.05F, 2.0F, 13.0F, 2.0F)
                        .texOffs(146, 87).addBox(-9.0F, -23.975F, 4.3F, 18.0F, 13.0F, 2.0F)
                        .texOffs(0, 95).addBox(-7.475F, -16.0F, -7.5F, 7.0F, 8.0F, 5.0F)
                        .texOffs(222, 101).addBox(0.525F, -15.975F, -7.475F, 7.0F, 8.0F, 5.0F)
                        .texOffs(0, 55).addBox(-3.375F, -18.025F, 3.95F, 7.0F, 7.0F, 4.0F)
                        .texOffs(88, 106).addBox(-5.525F, -9.0F, -6.5F, 5.0F, 6.0F, 5.0F)
                        .texOffs(108, 106).addBox(0.475F, -8.975F, -6.45F, 5.0F, 6.0F, 5.0F)
                        .texOffs(36, 34).addBox(0.4F, -24.975F, 5.45F, 1.0F, 8.0F, 2.0F)
                        .texOffs(236, 0).addBox(-1.4F, -24.0F, 5.475F, 1.0F, 7.0F, 2.0F)
                        .texOffs(242, 0).addBox(2.2F, -23.025F, 5.425F, 1.0F, 6.0F, 2.0F)
                        .texOffs(42, 34).addBox(-3.2F, -21.95F, 5.5F, 1.0F, 5.0F, 2.0F)
                        .texOffs(246, 46).addBox(3.1F, -15.95F, 4.4F, 2.0F, 4.0F, 3.0F),
                PartPose.offset(0F, -4F, 0F));
        torso.addOrReplaceChild("lath",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -26F, 0F, 0F, 0F, 0.069813F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-7.0F, -13.0F, -7.0F, 14.0F, 13.0F, 14.0F)
                        .texOffs(178, 114).addBox(-5.975F, -7.125F, -8.5F, 12.0F, 6.0F, 3.0F)
                        .texOffs(82, 49).addBox(-1.025F, -6.025F, -9.55F, 2.0F, 4.0F, 3.0F)
                        .texOffs(230, 114).addBox(-3.925F, -1.875F, -9.05F, 8.0F, 3.0F, 4.0F),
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
                        .texOffs(136, 27).addBox(-3.5F, -1.0F, -3.5F, 7.0F, 14.0F, 7.0F)
                        .texOffs(46, 75).addBox(-4.0F, 1.1F, -5.075F, 8.0F, 9.0F, 8.0F),
                PartPose.offset(5.28F, -23F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(98, 48).addBox(-3.05F, -1.05F, -3.05F, 6.0F, 12.0F, 6.0F)
                        .texOffs(222, 86).addBox(-3.4F, 2.975F, -3.575F, 7.0F, 8.0F, 7.0F)
                        .texOffs(206, 52).addBox(-4.525F, 8.5F, -6.475F, 9.0F, 3.0F, 11.0F)
                        .texOffs(0, 108).addBox(-3.625F, -0.85F, -5.925F, 7.0F, 5.0F, 4.0F),
                PartPose.offset(0F, 11.5F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(168, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 21.0F, 6.0F)
                        .texOffs(216, 0).addBox(1.16F, 1.05F, -4.475F, 3.0F, 15.0F, 7.0F)
                        .texOffs(164, 27).addBox(-3.475F, 2.0F, -3.475F, 7.0F, 14.0F, 7.0F)
                        .texOffs(0, 79).addBox(-4.5F, -4.0F, -4.45F, 9.0F, 7.0F, 9.0F),
                PartPose.offsetAndRotation(13.45F, -22.5F, 0F, 0F, 0F, -0.069813F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(192, 27).addBox(-3.025F, -0.975F, -3.025F, 6.0F, 15.0F, 6.0F)
                        .texOffs(122, 48).addBox(-3.55F, 1.075F, -3.55F, 7.0F, 11.0F, 7.0F)
                        .texOffs(36, 92).addBox(-4.45F, 13.025F, -4.425F, 9.0F, 5.0F, 9.0F)
                        .texOffs(178, 102).addBox(-2.025F, -1.1F, -5.025F, 6.0F, 9.0F, 3.0F)
                        .texOffs(24, 106).addBox(-3.95F, 10.0F, -4.025F, 8.0F, 4.0F, 8.0F)
                        .texOffs(216, 22).addBox(-1.0F, 17.0F, -4.4F, 2.0F, 6.0F, 2.0F)
                        .texOffs(150, 48).addBox(-2.9F, 16.975F, -3.6F, 2.0F, 5.0F, 2.0F)
                        .texOffs(246, 53).addBox(0.9F, 17.05F, -3.375F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(216, 31).addBox(-3.525F, -1.025F, -3.525F, 7.0F, 14.0F, 7.0F)
                        .texOffs(78, 75).addBox(-3.975F, 0.9F, -4.9F, 8.0F, 9.0F, 8.0F),
                PartPose.offset(-5.28F, -23F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(182, 48).addBox(-2.925F, -0.925F, -2.925F, 6.0F, 12.0F, 6.0F)
                        .texOffs(110, 91).addBox(-3.6F, 3.05F, -3.4F, 7.0F, 8.0F, 7.0F)
                        .texOffs(138, 102).addBox(-4.55F, 8.525F, -6.525F, 9.0F, 3.0F, 11.0F)
                        .texOffs(208, 114).addBox(-3.35F, -1.15F, -6.075F, 7.0F, 5.0F, 4.0F),
                PartPose.offset(0F, 11.5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(192, 0).addBox(-2.975F, -1.975F, -2.975F, 6.0F, 21.0F, 6.0F)
                        .texOffs(236, 9).addBox(-4.16F, 0.95F, -4.525F, 3.0F, 15.0F, 7.0F)
                        .texOffs(0, 34).addBox(-3.45F, 2.025F, -3.45F, 7.0F, 14.0F, 7.0F)
                        .texOffs(186, 86).addBox(-4.475F, -3.975F, -4.55F, 9.0F, 7.0F, 9.0F),
                PartPose.offsetAndRotation(-13.45F, -22.5F, 0F, 0F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(158, 48).addBox(-2.95F, -0.95F, -2.95F, 6.0F, 15.0F, 6.0F)
                        .texOffs(158, 69).addBox(-3.425F, 0.925F, -3.425F, 7.0F, 11.0F, 7.0F)
                        .texOffs(72, 92).addBox(-4.425F, 13.05F, -4.575F, 9.0F, 5.0F, 9.0F)
                        .texOffs(196, 102).addBox(-4.025F, -0.875F, -4.95F, 6.0F, 9.0F, 3.0F)
                        .texOffs(56, 106).addBox(-4.05F, 9.975F, -3.925F, 8.0F, 4.0F, 8.0F)
                        .texOffs(224, 22).addBox(-0.975F, 17.025F, -4.6F, 2.0F, 6.0F, 2.0F)
                        .texOffs(150, 55).addBox(-3.1F, 16.95F, -3.625F, 2.0F, 5.0F, 2.0F)
                        .texOffs(82, 56).addBox(1.125F, 17.075F, -3.35F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(0F, 18F, 0F));
        foreRight.addOrReplaceChild("held",
                CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-3.5F, -3.8F, -0.8F, 7F, 8F, 2F),
                PartPose.offset(0F, 24.12F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
