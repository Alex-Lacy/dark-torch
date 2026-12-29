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
                        .texOffs(196, 85).addBox(-7.475F, -4.975F, -5.025F, 15.0F, 7.0F, 10.0F),
                PartPose.offsetAndRotation(0F, -21F, 0F, 0F, 0F, -0.15708F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -22.0F, -4.0F, 2.0F, 23.0F, 10.0F)
                        .texOffs(24, 0).addBox(5.0F, -21.975F, -3.975F, 2.0F, 23.0F, 10.0F)
                        .texOffs(84, 0).addBox(-10.5F, -28.0F, -8.025F, 13.0F, 17.0F, 14.0F)
                        .texOffs(164, 27).addBox(-9.0F, -24.975F, -6.05F, 18.0F, 14.0F, 12.0F)
                        .texOffs(224, 27).addBox(5.975F, -26.0F, -7.975F, 2.0F, 20.0F, 2.0F)
                        .texOffs(204, 64).addBox(-7.025F, -12.0F, -4.525F, 14.0F, 12.0F, 9.0F)
                        .texOffs(0, 58).addBox(-10.475F, -22.025F, -9.45F, 9.0F, 13.0F, 5.0F)
                        .texOffs(146, 78).addBox(1.025F, -24.0F, -6.95F, 8.0F, 15.0F, 2.0F)
                        .texOffs(166, 94).addBox(-7.525F, -13.025F, -7.475F, 7.0F, 11.0F, 5.0F)
                        .texOffs(156, 46).addBox(-2.975F, -13.075F, -6.025F, 2.0F, 12.0F, 2.0F)
                        .texOffs(28, 58).addBox(0.975F, -12.9F, -5.9F, 2.0F, 12.0F, 2.0F)
                        .texOffs(0, 101).addBox(-8.0F, -23.025F, 4.7F, 16.0F, 12.0F, 2.0F)
                        .texOffs(190, 116).addBox(-3.4F, -17.0F, 5.05F, 7.0F, 7.0F, 4.0F)
                        .texOffs(212, 116).addBox(2.45F, -15.975F, -8.45F, 7.0F, 6.0F, 5.0F)
                        .texOffs(240, 43).addBox(0.425F, -24.025F, 6.5F, 1.0F, 8.0F, 2.0F)
                        .texOffs(246, 43).addBox(-1.4F, -23.0F, 6.525F, 1.0F, 7.0F, 2.0F)
                        .texOffs(232, 45).addBox(2.2F, -21.95F, 6.475F, 1.0F, 6.0F, 2.0F)
                        .texOffs(248, 27).addBox(-3.2F, -21.05F, 6.55F, 1.0F, 5.0F, 2.0F)
                        .texOffs(246, 85).addBox(3.075F, -14.95F, 5.45F, 2.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.20944F, 0F, 0F));
        torso.addOrReplaceChild("lath",
                CubeListBuilder.create()
                        .texOffs(232, 27).addBox(5.05F, -12.025F, 3.025F, 2.0F, 16.0F, 2.0F)
                        .texOffs(240, 27).addBox(6.95F, -8.975F, 1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(0F, -25F, 0F, 0F, 0F, 0.069813F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(84, 31).addBox(-6.975F, -13.0F, -7.0F, 14.0F, 12.0F, 14.0F)
                        .texOffs(168, 53).addBox(-8.5F, -11.975F, -5.5F, 5.0F, 10.0F, 13.0F)
                        .texOffs(168, 110).addBox(-7.45F, -8.075F, -9.55F, 7.0F, 9.0F, 4.0F)
                        .texOffs(252, 0).addBox(4.55F, -7.95F, -8.4F, 1.0F, 10.0F, 1.0F)
                        .texOffs(128, 124).addBox(-6.05F, -4.05F, -10.1F, 8.0F, 6.0F, 4.0F)
                        .texOffs(204, 53).addBox(-0.5F, -6.975F, -7.875F, 7.0F, 7.0F, 2.0F),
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
                        .texOffs(140, 28).addBox(-2.475F, -1.025F, -2.5F, 5.0F, 13.0F, 5.0F)
                        .texOffs(116, 97).addBox(-2.95F, 0.95F, -3.95F, 6.0F, 8.0F, 6.0F),
                PartPose.offset(4.8F, -21F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(146, 95).addBox(-1.975F, -1.05F, -1.975F, 4.0F, 11.0F, 4.0F)
                        .texOffs(36, 57).addBox(-2.525F, 3.025F, -2.525F, 5.0F, 7.0F, 5.0F)
                        .texOffs(56, 57).addBox(-3.55F, 7.5F, -5.45F, 7.0F, 3.0F, 9.0F)
                        .texOffs(84, 126).addBox(-2.575F, -0.85F, -4.975F, 5.0F, 5.0F, 4.0F),
                PartPose.offset(0F, 10.5F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(140, 46).addBox(-2.0F, -1.95F, -2.0F, 4.0F, 14.0F, 4.0F)
                        .texOffs(190, 102).addBox(-3.525F, -4.0F, -3.475F, 7.0F, 7.0F, 7.0F)
                        .texOffs(0, 115).addBox(0.4F, 1.1F, -3.525F, 3.0F, 8.0F, 5.0F)
                        .texOffs(88, 57).addBox(-2.45F, 1.975F, -2.45F, 5.0F, 7.0F, 5.0F),
                PartPose.offsetAndRotation(12.1F, -22F, 0F, -0.20944F, 0F, -0.069813F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(16, 115).addBox(-2.025F, -0.875F, -2.025F, 4.0F, 9.0F, 4.0F)
                        .texOffs(108, 57).addBox(-3.425F, 7.0F, -3.425F, 7.0F, 5.0F, 7.0F)
                        .texOffs(236, 116).addBox(-2.425F, 1.125F, -2.55F, 5.0F, 5.0F, 5.0F)
                        .texOffs(152, 124).addBox(-3.05F, 4.025F, -2.95F, 6.0F, 4.0F, 6.0F)
                        .texOffs(156, 60).addBox(-0.475F, 11.025F, -3.4F, 1.0F, 6.0F, 2.0F)
                        .texOffs(176, 123).addBox(-1.075F, -1.15F, -4.05F, 4.0F, 4.0F, 3.0F)
                        .texOffs(162, 60).addBox(-1.55F, 10.975F, -2.425F, 1.0F, 5.0F, 2.0F)
                        .texOffs(250, 63).addBox(0.475F, 11.05F, -2.575F, 1.0F, 5.0F, 2.0F),
                PartPose.offset(0F, 10.5F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(168, 76).addBox(-3.475F, -0.95F, -3.5F, 7.0F, 11.0F, 7.0F)
                        .texOffs(218, 102).addBox(-4.0F, 1.075F, -5.05F, 8.0F, 6.0F, 8.0F),
                PartPose.offset(-4.8F, -17F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(92, 97).addBox(-3.0F, -0.925F, -3.025F, 6.0F, 9.0F, 6.0F)
                        .texOffs(140, 110).addBox(-3.45F, -1.1F, -7.5F, 7.0F, 7.0F, 7.0F)
                        .texOffs(88, 112).addBox(-4.525F, 5.5F, -6.45F, 9.0F, 3.0F, 11.0F)
                        .texOffs(56, 115).addBox(-3.575F, 2.975F, -3.575F, 7.0F, 5.0F, 7.0F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-4.5F, -2.0F, -4.5F, 9.0F, 24.0F, 9.0F)
                        .texOffs(138, 0).addBox(-5.3F, 0.975F, -6.0F, 3.0F, 18.0F, 10.0F)
                        .texOffs(164, 0).addBox(-6.0F, -7.0F, -5.95F, 12.0F, 15.0F, 12.0F)
                        .texOffs(212, 0).addBox(-4.975F, 2.0F, -5.0F, 10.0F, 17.0F, 10.0F)
                        .texOffs(92, 78).addBox(-7.5F, -8.0F, -6.975F, 13.0F, 5.0F, 14.0F)
                        .texOffs(0, 83).addBox(-5.475F, 14.0F, -5.475F, 11.0F, 7.0F, 11.0F),
                PartPose.offsetAndRotation(-13.15F, -20.5F, 0F, -0.20944F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-4.475F, -0.975F, -4.475F, 9.0F, 16.0F, 9.0F)
                        .texOffs(36, 33).addBox(-5.975F, 1.05F, -5.925F, 12.0F, 12.0F, 12.0F)
                        .texOffs(44, 83).addBox(-5.95F, 14.025F, -6.075F, 12.0F, 5.0F, 12.0F)
                        .texOffs(44, 100).addBox(-5.525F, 11.0F, -5.525F, 11.0F, 4.0F, 11.0F)
                        .texOffs(32, 115).addBox(-5.5F, -1.125F, -6.55F, 9.0F, 10.0F, 3.0F)
                        .texOffs(28, 72).addBox(-1.5F, 18.0F, -6.6F, 3.0F, 5.0F, 3.0F)
                        .texOffs(128, 111).addBox(-4.45F, 18.025F, -5.4F, 3.0F, 4.0F, 3.0F)
                        .texOffs(102, 126).addBox(1.45F, 17.975F, -5.6F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(0F, 20.5F, 0F));
        foreRight.addOrReplaceChild("held",
                CubeListBuilder.create()
                        .texOffs(222, 54).addBox(-3.5F, -3.8F, -0.8F, 7F, 8F, 2F),
                PartPose.offset(0F, 26.22F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
