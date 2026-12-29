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
                        .texOffs(102, 79).addBox(-14.5F, -5.0F, -10.5F, 29.0F, 7.0F, 21.0F),
                PartPose.offset(0F, -17F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-14.0F, -31.0F, -9.5F, 2.0F, 32.0F, 21.0F)
                        .texOffs(0, 0).addBox(12.0F, -30.975F, -9.475F, 2.0F, 32.0F, 21.0F)
                        .texOffs(46, 0).addBox(-17.0F, -36.75F, -12.5F, 10.0F, 24.0F, 25.0F)
                        .texOffs(46, 0).addBox(7.0F, -36.725F, -12.475F, 10.0F, 24.0F, 25.0F)
                        .texOffs(116, 0).addBox(-16.0F, -34.0F, -11.525F, 32.0F, 19.0F, 23.0F)
                        .texOffs(116, 42).addBox(-13.975F, -16.025F, -10.0F, 28.0F, 17.0F, 20.0F)
                        .texOffs(0, 82).addBox(-18.0F, -41.0F, -9.0F, 10.0F, 5.0F, 20.0F)
                        .texOffs(0, 82).addBox(8.0F, -40.975F, -8.975F, 10.0F, 5.0F, 20.0F)
                        .texOffs(226, 0).addBox(3.0F, -32.0F, -13.6F, 2.0F, 22.0F, 2.0F)
                        .texOffs(234, 0).addBox(-3.0F, -17.0F, -11.45F, 2.0F, 17.0F, 2.0F)
                        .texOffs(234, 0).addBox(1.025F, -16.975F, -11.55F, 2.0F, 17.0F, 2.0F)
                        .texOffs(122, 150).addBox(-15.0F, -31.975F, 10.2F, 30.0F, 17.0F, 2.0F)
                        .texOffs(60, 82).addBox(-7.5F, -31.025F, -12.525F, 15.0F, 17.0F, 2.0F)
                        .texOffs(0, 131).addBox(-15.5F, -13.0F, -12.9F, 15.0F, 10.0F, 6.0F)
                        .texOffs(60, 170).addBox(-15.975F, -12.025F, 5.9F, 12.0F, 10.0F, 6.0F)
                        .texOffs(0, 131).addBox(0.5F, -12.975F, -13.1F, 15.0F, 10.0F, 6.0F)
                        .texOffs(60, 170).addBox(4.025F, -11.95F, 6.125F, 12.0F, 10.0F, 6.0F)
                        .texOffs(226, 24).addBox(-7.975F, -27.025F, -14.5F, 10.0F, 12.0F, 3.0F)
                        .texOffs(212, 66).addBox(-3.5F, -26.0F, 10.525F, 7.0F, 7.0F, 4.0F)
                        .texOffs(242, 0).addBox(0.4F, -33.0F, 12.0F, 1.0F, 8.0F, 2.0F)
                        .texOffs(248, 0).addBox(-1.4F, -32.025F, 12.025F, 1.0F, 7.0F, 2.0F)
                        .texOffs(248, 9).addBox(2.2F, -30.95F, 11.975F, 1.0F, 6.0F, 2.0F)
                        .texOffs(242, 10).addBox(-3.2F, -29.975F, 12.05F, 1.0F, 5.0F, 2.0F)
                        .texOffs(242, 17).addBox(2.975F, -24.0F, 10.95F, 2.0F, 4.0F, 3.0F),
                PartPose.offset(0F, -4F, 0F));
        torso.addOrReplaceChild("lath",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -34F, 0F, 0F, 0F, 0.069813F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(202, 79).addBox(-6.5F, -12.95F, -7.025F, 13.0F, 14.0F, 14.0F)
                        .texOffs(182, 137).addBox(-6.1F, -7.1F, -8.575F, 12.0F, 6.0F, 3.0F)
                        .texOffs(212, 137).addBox(-6.375F, -5.025F, -10.1F, 13.0F, 5.0F, 4.0F)
                        .texOffs(102, 49).addBox(-1.95F, -7.05F, -10.45F, 4.0F, 5.0F, 3.0F),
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
                        .texOffs(44, 107).addBox(-6.0F, -1.025F, -6.0F, 12.0F, 11.0F, 12.0F)
                        .texOffs(186, 150).addBox(-6.55F, 0.9F, -7.575F, 13.0F, 6.0F, 13.0F),
                PartPose.offset(8.16F, -17F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(70, 130).addBox(-5.55F, -1.05F, -5.55F, 11.0F, 9.0F, 11.0F)
                        .texOffs(0, 156).addBox(-6.95F, 5.5F, -8.95F, 14.0F, 3.0F, 16.0F)
                        .texOffs(114, 130).addBox(-6.075F, 2.925F, -6.075F, 12.0F, 5.0F, 12.0F)
                        .texOffs(0, 175).addBox(-5.875F, -0.875F, -8.525F, 12.0F, 5.0F, 4.0F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(46, 49).addBox(-6.975F, -11.0F, -7.0F, 14.0F, 19.0F, 14.0F)
                        .texOffs(0, 53).addBox(-5.5F, -2.0F, -5.5F, 11.0F, 18.0F, 11.0F)
                        .texOffs(212, 42).addBox(3.06F, 0.95F, -6.95F, 3.0F, 12.0F, 12.0F)
                        .texOffs(92, 107).addBox(-5.975F, 2.025F, -5.975F, 12.0F, 11.0F, 12.0F)
                        .texOffs(140, 107).addBox(-6.475F, -12.0F, -8.0F, 15.0F, 5.0F, 16.0F)
                        .texOffs(70, 150).addBox(-6.525F, 7.975F, -6.5F, 13.0F, 7.0F, 13.0F),
                PartPose.offsetAndRotation(21.2F, -28F, 0F, 0F, 0F, -0.069813F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(0, 107).addBox(-5.525F, -1.0F, -5.525F, 11.0F, 13.0F, 11.0F)
                        .texOffs(202, 107).addBox(-6.05F, 0.925F, -6.05F, 12.0F, 9.0F, 12.0F)
                        .texOffs(122, 169).addBox(-7.05F, 10.975F, -6.925F, 14.0F, 5.0F, 14.0F)
                        .texOffs(178, 169).addBox(-6.575F, 8.1F, -6.525F, 13.0F, 4.0F, 13.0F)
                        .texOffs(42, 131).addBox(-4.6F, -1.075F, -7.5F, 11.0F, 7.0F, 3.0F)
                        .texOffs(234, 66).addBox(-2.0F, 15.0F, -8.025F, 4.0F, 6.0F, 4.0F)
                        .texOffs(162, 138).addBox(-6.125F, 14.95F, -6.875F, 4.0F, 5.0F, 4.0F)
                        .texOffs(162, 138).addBox(1.875F, 15.075F, -7.125F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(44, 107).addBox(-6.025F, -0.95F, -6.025F, 12.0F, 11.0F, 12.0F)
                        .texOffs(186, 150).addBox(-6.425F, 1.125F, -7.4F, 13.0F, 6.0F, 13.0F),
                PartPose.offset(-8.16F, -17F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(70, 130).addBox(-5.425F, -0.925F, -5.425F, 11.0F, 9.0F, 11.0F)
                        .texOffs(0, 156).addBox(-6.925F, 5.525F, -9.05F, 14.0F, 3.0F, 16.0F)
                        .texOffs(114, 130).addBox(-5.9F, 2.9F, -5.9F, 12.0F, 5.0F, 12.0F)
                        .texOffs(0, 175).addBox(-5.85F, -1.125F, -8.45F, 12.0F, 5.0F, 4.0F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(46, 49).addBox(-7.025F, -10.975F, -6.975F, 14.0F, 19.0F, 14.0F)
                        .texOffs(0, 53).addBox(-5.475F, -1.975F, -5.475F, 11.0F, 18.0F, 11.0F)
                        .texOffs(212, 42).addBox(-6.06F, 1.075F, -7.05F, 3.0F, 12.0F, 12.0F)
                        .texOffs(92, 107).addBox(-5.95F, 1.975F, -5.95F, 12.0F, 11.0F, 12.0F)
                        .texOffs(140, 107).addBox(-8.475F, -11.975F, -7.975F, 15.0F, 5.0F, 16.0F)
                        .texOffs(70, 150).addBox(-6.45F, 8.05F, -6.475F, 13.0F, 7.0F, 13.0F),
                PartPose.offsetAndRotation(-21.2F, -28F, 0F, 0F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(0, 107).addBox(-5.45F, -0.975F, -5.45F, 11.0F, 13.0F, 11.0F)
                        .texOffs(202, 107).addBox(-5.925F, 1.1F, -5.925F, 12.0F, 9.0F, 12.0F)
                        .texOffs(122, 169).addBox(-7.075F, 11.05F, -7.075F, 14.0F, 5.0F, 14.0F)
                        .texOffs(178, 169).addBox(-6.4F, 8.125F, -6.45F, 13.0F, 4.0F, 13.0F)
                        .texOffs(42, 131).addBox(-6.6F, -0.9F, -7.475F, 11.0F, 7.0F, 3.0F)
                        .texOffs(234, 66).addBox(-2.025F, 15.025F, -7.95F, 4.0F, 6.0F, 4.0F)
                        .texOffs(162, 138).addBox(-6.15F, 14.925F, -6.85F, 4.0F, 5.0F, 4.0F)
                        .texOffs(162, 138).addBox(1.85F, 15.1F, -7.15F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(0F, 15F, 0F));
        foreRight.addOrReplaceChild("held",
                CubeListBuilder.create()
                        .texOffs(164, 128).addBox(-3.5F, -3.8F, -0.8F, 7F, 8F, 2F),
                PartPose.offset(0F, 21.6F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
