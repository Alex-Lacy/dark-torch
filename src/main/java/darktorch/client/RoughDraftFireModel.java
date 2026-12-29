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
public class RoughDraftFireModel extends EntityModel<LivingEntityRenderState> {
    public RoughDraftFireModel(ModelPart root) {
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
                        .texOffs(166, 35).addBox(-4.975F, -5.025F, -3.525F, 10.0F, 7.0F, 7.0F),
                PartPose.offset(0F, -25F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -23.0F, -2.5F, 2.0F, 24.0F, 7.0F)
                        .texOffs(18, 0).addBox(2.5F, -22.975F, -2.475F, 2.0F, 24.0F, 7.0F)
                        .texOffs(36, 0).addBox(-6.5F, -26.0F, -4.525F, 13.0F, 15.0F, 9.0F)
                        .texOffs(150, 0).addBox(-4.0F, -12.025F, -3.0F, 8.0F, 13.0F, 6.0F)
                        .texOffs(210, 0).addBox(-4.475F, -24.0F, -5.5F, 9.0F, 16.0F, 2.0F)
                        .texOffs(232, 0).addBox(-6.525F, -29.0F, 1.95F, 5.0F, 14.0F, 3.0F)
                        .texOffs(232, 17).addBox(-5.0F, -9.95F, -2.975F, 2.0F, 11.0F, 6.0F)
                        .texOffs(210, 18).addBox(1.475F, -28.975F, 1.975F, 5.0F, 14.0F, 3.0F)
                        .texOffs(150, 19).addBox(3.0F, -10.05F, -3.025F, 2.0F, 11.0F, 6.0F)
                        .texOffs(248, 0).addBox(-2.975F, -12.975F, -4.45F, 2.0F, 13.0F, 2.0F)
                        .texOffs(248, 15).addBox(1.025F, -13.025F, -4.55F, 2.0F, 13.0F, 2.0F)
                        .texOffs(76, 24).addBox(-5.475F, -23.975F, 3.2F, 11.0F, 13.0F, 2.0F)
                        .texOffs(200, 35).addBox(-7.45F, -25.975F, -6.0F, 3.0F, 8.0F, 6.0F)
                        .texOffs(122, 37).addBox(4.55F, -26.025F, -5.975F, 3.0F, 8.0F, 6.0F)
                        .texOffs(222, 49).addBox(-3.5F, -17.95F, 3.55F, 7.0F, 7.0F, 4.0F)
                        .texOffs(242, 34).addBox(0.4F, -25.0F, 5.075F, 1.0F, 8.0F, 2.0F)
                        .texOffs(76, 52).addBox(-6.125F, -17.025F, -6.1F, 4.0F, 6.0F, 4.0F)
                        .texOffs(92, 52).addBox(1.875F, -17.05F, -5.875F, 4.0F, 6.0F, 4.0F)
                        .texOffs(144, 37).addBox(-1.4F, -23.95F, 4.925F, 1.0F, 7.0F, 2.0F)
                        .texOffs(116, 39).addBox(2.2F, -22.925F, 5.1F, 1.0F, 6.0F, 2.0F)
                        .texOffs(250, 54).addBox(-3.2F, -21.975F, 4.9F, 1.0F, 5.0F, 2.0F)
                        .texOffs(206, 61).addBox(2.875F, -16.0F, 4.0F, 2.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.38397F, 0F, 0F));
        torso.addOrReplaceChild("lath",
                CubeListBuilder.create()
                        .texOffs(226, 18).addBox(-5.525F, -7.0F, 3.475F, 1.0F, 12.0F, 2.0F)
                        .texOffs(248, 30).addBox(4.475F, -6.975F, 3.425F, 1.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(0F, -26F, 0F, 0F, 0F, 0.069813F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-5.5F, -13.0F, -7.0F, 11.0F, 12.0F, 12.0F)
                        .texOffs(76, 39).addBox(-5.55F, -14.95F, 2.5F, 3.0F, 10.0F, 3.0F)
                        .texOffs(88, 39).addBox(2.45F, -15.05F, 2.525F, 3.0F, 10.0F, 3.0F)
                        .texOffs(190, 49).addBox(-5.425F, -7.9F, -8.475F, 3.0F, 7.0F, 5.0F)
                        .texOffs(206, 49).addBox(2.575F, -8.1F, -8.45F, 3.0F, 7.0F, 5.0F)
                        .texOffs(44, 53).addBox(-2.9F, -6.95F, -8.025F, 6.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0F, -26F, -1.32F, -0.38397F, 0F, 0F));
        PartDefinition rack = head.addOrReplaceChild("rack",
                CubeListBuilder.create()
                        .texOffs(62, 102).addBox(-10.5F, 3.8F, -2F, 21F, 1F, 2F)
                        .texOffs(0, 111).addBox(-10.5F, -4.8F, -1.5F, 21F, 1F, 2F)
                        .texOffs(0, 93).addBox(-10F, -4F, -0.2F, 20F, 8F, 1F)
                        .texOffs(108, 82).addBox(-3.75F, -4F, -1.5F, 1F, 8F, 1F)
                        .texOffs(112, 82).addBox(2.75F, -4F, -1.5F, 1F, 8F, 1F),
                PartPose.offset(0F, -11.5F, -7.5F));
        rack.addOrReplaceChild("tile_aleph",
                CubeListBuilder.create()
                        .texOffs(42, 93).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(6.5F, 0F, 0F));
        rack.addOrReplaceChild("tile_bet",
                CubeListBuilder.create()
                        .texOffs(56, 93).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_shin",
                CubeListBuilder.create()
                        .texOffs(70, 93).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_chet",
                CubeListBuilder.create()
                        .texOffs(84, 93).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_mem",
                CubeListBuilder.create()
                        .texOffs(98, 93).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 4F));
        rack.addOrReplaceChild("tile_nun",
                CubeListBuilder.create()
                        .texOffs(112, 93).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(-6.5F, 0F, 4F));
        rack.addOrReplaceChild("tile_tav",
                CubeListBuilder.create()
                        .texOffs(0, 102).addBox(-3F, -4F, -1.2F, 6F, 8F, 1F),
                PartPose.offset(-6.5F, 0F, 4F));
        PartDefinition legLeft = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(178, 0).addBox(-2.0F, -0.975F, -2.0F, 4.0F, 15.0F, 4.0F)
                        .texOffs(102, 24).addBox(-2.475F, 1.1F, -3.6F, 5.0F, 10.0F, 5.0F),
                PartPose.offset(4.08F, -25F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(166, 19).addBox(-1.45F, -0.95F, -1.525F, 3.0F, 13.0F, 3.0F)
                        .texOffs(100, 39).addBox(-2.075F, 3.0F, -2.05F, 4.0F, 9.0F, 4.0F)
                        .texOffs(60, 53).addBox(-1.85F, -0.85F, -4.5F, 4.0F, 5.0F, 4.0F)
                        .texOffs(0, 59).addBox(-3.1F, 8.0F, -5.0F, 6.0F, 3.0F, 6.0F)
                        .texOffs(88, 62).addBox(-1.825F, 11.125F, -6.45F, 4.0F, 2.0F, 5.0F),
                PartPose.offset(0F, 12.5F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(126, 0).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 18.0F, 3.0F)
                        .texOffs(178, 19).addBox(0.02F, 1.075F, -2.95F, 3.0F, 12.0F, 4.0F)
                        .texOffs(192, 19).addBox(-2.025F, -9.0F, 1.55F, 4.0F, 13.0F, 3.0F)
                        .texOffs(0, 31).addBox(-2.05F, 2.0F, -2.025F, 4.0F, 11.0F, 4.0F)
                        .texOffs(150, 36).addBox(0.975F, -5.0F, 3.05F, 2.0F, 12.0F, 2.0F)
                        .texOffs(36, 40).addBox(-2.95F, -3.975F, -2.925F, 6.0F, 7.0F, 6.0F),
                PartPose.offsetAndRotation(10.25F, -23.5F, 0F, -0.38397F, 0F, -0.069813F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(126, 21).addBox(-1.55F, -1.05F, -1.55F, 3.0F, 13.0F, 3.0F)
                        .texOffs(60, 40).addBox(-1.9F, 1.125F, -1.925F, 4.0F, 9.0F, 4.0F)
                        .texOffs(116, 51).addBox(-2.925F, 10.975F, -2.9F, 6.0F, 5.0F, 6.0F)
                        .texOffs(244, 44).addBox(-0.575F, -0.875F, -3.55F, 3.0F, 7.0F, 3.0F)
                        .texOffs(222, 60).addBox(-2.4F, 8.025F, -2.525F, 5.0F, 4.0F, 5.0F)
                        .texOffs(108, 52).addBox(-0.5F, 15.0F, -2.875F, 1.0F, 6.0F, 2.0F)
                        .texOffs(24, 59).addBox(-1.6F, 14.975F, -2.125F, 1.0F, 5.0F, 2.0F)
                        .texOffs(108, 60).addBox(0.6F, 15.05F, -1.85F, 1.0F, 5.0F, 2.0F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(194, 0).addBox(-1.975F, -1.025F, -1.975F, 4.0F, 15.0F, 4.0F)
                        .texOffs(16, 31).addBox(-2.525F, 0.9F, -3.375F, 5.0F, 10.0F, 5.0F),
                PartPose.offset(-4.08F, -25F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(138, 21).addBox(-1.425F, -0.925F, -1.425F, 3.0F, 13.0F, 3.0F)
                        .texOffs(0, 46).addBox(-2.1F, 2.975F, -2.075F, 4.0F, 9.0F, 4.0F)
                        .texOffs(190, 61).addBox(-2.15F, -1.15F, -4.475F, 4.0F, 5.0F, 4.0F)
                        .texOffs(44, 62).addBox(-2.875F, 7.95F, -4.975F, 6.0F, 3.0F, 6.0F)
                        .texOffs(114, 62).addBox(-2.175F, 10.875F, -6.575F, 4.0F, 2.0F, 5.0F),
                PartPose.offset(0F, 12.5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(138, 0).addBox(-1.475F, -1.975F, -1.475F, 3.0F, 18.0F, 3.0F)
                        .texOffs(36, 24).addBox(-3.02F, 0.925F, -3.05F, 3.0F, 12.0F, 4.0F)
                        .texOffs(50, 24).addBox(-1.95F, -8.975F, 1.425F, 4.0F, 13.0F, 3.0F)
                        .texOffs(226, 34).addBox(-1.925F, 2.025F, -1.95F, 4.0F, 11.0F, 4.0F)
                        .texOffs(158, 36).addBox(-3.025F, -4.975F, 2.95F, 2.0F, 12.0F, 2.0F)
                        .texOffs(166, 49).addBox(-3.05F, -3.95F, -3.075F, 6.0F, 7.0F, 6.0F),
                PartPose.offsetAndRotation(-10.25F, -23.5F, 0F, -0.38397F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(64, 24).addBox(-1.575F, -1.075F, -1.4F, 3.0F, 13.0F, 3.0F)
                        .texOffs(16, 46).addBox(-1.875F, 0.875F, -1.9F, 4.0F, 9.0F, 4.0F)
                        .texOffs(140, 51).addBox(-3.075F, 11.05F, -3.1F, 6.0F, 5.0F, 6.0F)
                        .texOffs(32, 53).addBox(-2.575F, -1.125F, -3.425F, 3.0F, 7.0F, 3.0F)
                        .texOffs(68, 62).addBox(-2.6F, 8.1F, -2.425F, 5.0F, 4.0F, 5.0F)
                        .texOffs(244, 54).addBox(-0.475F, 15.025F, -3.125F, 1.0F, 6.0F, 2.0F)
                        .texOffs(216, 61).addBox(-1.375F, 14.95F, -2.15F, 1.0F, 5.0F, 2.0F)
                        .texOffs(250, 61).addBox(0.625F, 15.075F, -1.825F, 1.0F, 5.0F, 2.0F),
                PartPose.offset(0F, 15F, 0F));
        foreRight.addOrReplaceChild("held",
                CubeListBuilder.create()
                        .texOffs(90, 82).addBox(-3.5F, -3.8F, -0.8F, 7F, 8F, 2F),
                PartPose.offset(0F, 21.6F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
