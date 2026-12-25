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
                        .texOffs(64, 50).addBox(-6.8F, -5F, -4.4F, 14F, 7F, 9F),
                PartPose.offset(0F, -25F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.5F, -26F, -5.5F, 17F, 16F, 11F)
                        .texOffs(40, 27).addBox(-7.14F, -10.4F, -4.95F, 14F, 11F, 10F)
                        .texOffs(110, 50).addBox(-5.1F, -20.8F, -7F, 6F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.38397F, 0F, 0F));
        torso.addOrReplaceChild("lath",
                CubeListBuilder.create()
                        .texOffs(116, 82).addBox(-5.78F, -3F, -1F, 2F, 6F, 2F)
                        .texOffs(120, 70).addBox(3.4F, -5F, 1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, -26F, 0F, 0F, 0F, 0.069813F));
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-7F, -13F, -7F, 14F, 13F, 13F)
                        .texOffs(0, 82).addBox(-8F, -6F, -8F, 16F, 6F, 5F),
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
                        .texOffs(88, 27).addBox(-3F, -1F, -3F, 6F, 14F, 6F),
                PartPose.offset(4.08F, -25F, 0F));
        legLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(24, 50).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F)
                        .texOffs(0, 70).addBox(-3.5F, 9.5F, -5.5F, 7F, 3F, 9F),
                PartPose.offset(0F, 12.5F, 0F));
        PartDefinition armLeft = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-2.5F, -2.5F, -2.5F, 5F, 18F, 5F)
                        .texOffs(32, 70).addBox(-3.5F, -3.5F, -3.5F, 7F, 5F, 7F),
                PartPose.offsetAndRotation(10.25F, -23.5F, 0F, -0.38397F, 0F, -0.069813F));
        armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(110, 0).addBox(-2F, 0F, -2F, 4F, 13F, 4F)
                        .texOffs(42, 82).addBox(-3F, 10.6F, -3F, 6F, 5F, 6F)
                        .texOffs(30, 102).addBox(-2.5F, 15.6F, -2.5F, 2F, 4F, 2F)
                        .texOffs(38, 102).addBox(0.5F, 15.6F, -2.5F, 2F, 4F, 2F)
                        .texOffs(14, 102).addBox(-1F, 15.6F, -3F, 2F, 5F, 2F),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition legRight = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-3F, -1F, -3F, 6F, 14F, 6F),
                PartPose.offset(-4.08F, -25F, 0F));
        legRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(44, 50).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F)
                        .texOffs(60, 70).addBox(-3.5F, 9.5F, -5.5F, 7F, 3F, 9F),
                PartPose.offset(0F, 12.5F, 0F));
        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(20, 27).addBox(-2.5F, -2.5F, -2.5F, 5F, 18F, 5F)
                        .texOffs(92, 70).addBox(-3.5F, -3.5F, -3.5F, 7F, 5F, 7F),
                PartPose.offsetAndRotation(-10.25F, -23.5F, 0F, -0.38397F, 0F, 0.069813F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(112, 27).addBox(-2F, 0F, -2F, 4F, 13F, 4F)
                        .texOffs(66, 82).addBox(-3F, 10.6F, -3F, 6F, 5F, 6F)
                        .texOffs(46, 102).addBox(-2.5F, 15.6F, -2.5F, 2F, 4F, 2F)
                        .texOffs(54, 102).addBox(0.5F, 15.6F, -2.5F, 2F, 4F, 2F)
                        .texOffs(22, 102).addBox(-1F, 15.6F, -3F, 2F, 5F, 2F),
                PartPose.offset(0F, 15F, 0F));
        foreRight.addOrReplaceChild("held",
                CubeListBuilder.create()
                        .texOffs(90, 82).addBox(-3.5F, -3.8F, -0.8F, 7F, 8F, 2F),
                PartPose.offset(0F, 21.6F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
