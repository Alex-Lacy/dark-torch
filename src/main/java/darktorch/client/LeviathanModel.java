// Written by tools/sculpt.py from tools/creatures/leviathan.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** His eyes are like the eyelids of the morning. */
public class LeviathanModel extends EntityModel<LivingEntityRenderState> {
    public LeviathanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("link_0",
                CubeListBuilder.create()
                        .texOffs(168, 219).addBox(-9.5F, -6.84F, -1F, 19F, 14F, 18F)
                        .texOffs(238, 143).addBox(-7.22F, -9.5F, -1F, 14F, 19F, 18F)
                        .texOffs(274, 252).addBox(-1.5F, -15.5F, -1F, 3F, 8F, 17F),
                PartPose.offset(0F, -2F, -24.5F));
        root.addOrReplaceChild("link_1",
                CubeListBuilder.create()
                        .texOffs(160, 183).addBox(-11F, -7.92F, -1F, 22F, 16F, 18F)
                        .texOffs(182, 101).addBox(-8.36F, -11F, -1F, 17F, 22F, 18F)
                        .texOffs(470, 183).addBox(-1.5F, -22F, -1F, 3F, 13F, 17F),
                PartPose.offset(0F, -2F, -9F));
        root.addOrReplaceChild("link_2",
                CubeListBuilder.create()
                        .texOffs(302, 143).addBox(-13F, -9.36F, -1F, 26F, 19F, 18F)
                        .texOffs(434, 0).addBox(-9.88F, -13F, -1F, 20F, 26F, 18F)
                        .texOffs(240, 183).addBox(-1.5F, -28F, -1F, 3F, 17F, 17F),
                PartPose.offset(0F, -2F, 6.5F));
        PartDefinition link3 = root.addOrReplaceChild("link_3",
                CubeListBuilder.create()
                        .texOffs(252, 101).addBox(-15F, -10.8F, -1F, 30F, 22F, 18F)
                        .texOffs(352, 0).addBox(-11.4F, -15F, -1F, 23F, 30F, 18F)
                        .texOffs(198, 143).addBox(-1.5F, -34F, -1F, 3F, 21F, 17F),
                PartPose.offset(0F, -2F, 22F));
        root.addOrReplaceChild("link_4",
                CubeListBuilder.create()
                        .texOffs(410, 53).addBox(-16.5F, -11.88F, -1F, 33F, 24F, 18F)
                        .texOffs(180, 0).addBox(-12.54F, -16.5F, -1F, 25F, 33F, 18F)
                        .texOffs(0, 101).addBox(-1.5F, -39.5F, -1F, 3F, 25F, 17F),
                PartPose.offset(0F, -2F, 37.5F));
        root.addOrReplaceChild("link_5",
                CubeListBuilder.create()
                        .texOffs(198, 53).addBox(-17.5F, -12.6F, -1F, 35F, 25F, 18F)
                        .texOffs(0, 0).addBox(-13.3F, -17.5F, -1F, 27F, 35F, 18F)
                        .texOffs(142, 101).addBox(-1.5F, -39.5F, -1F, 3F, 24F, 17F),
                PartPose.offset(0F, -2F, 53F));
        root.addOrReplaceChild("link_6",
                CubeListBuilder.create()
                        .texOffs(304, 53).addBox(-17.5F, -12.6F, -1F, 35F, 25F, 18F)
                        .texOffs(90, 0).addBox(-13.3F, -17.5F, -1F, 27F, 35F, 18F)
                        .texOffs(82, 53).addBox(-1.5F, -42.5F, -1F, 3F, 27F, 17F),
                PartPose.offset(0F, -2F, 68.5F));
        root.addOrReplaceChild("link_7",
                CubeListBuilder.create()
                        .texOffs(40, 101).addBox(-16.5F, -11.88F, -1F, 33F, 24F, 18F)
                        .texOffs(266, 0).addBox(-12.54F, -16.5F, -1F, 25F, 33F, 18F)
                        .texOffs(158, 143).addBox(-1.5F, -36.5F, -1F, 3F, 22F, 17F),
                PartPose.offset(0F, -2F, 84F));
        PartDefinition link8 = root.addOrReplaceChild("link_8",
                CubeListBuilder.create()
                        .texOffs(348, 101).addBox(-15F, -10.8F, -1F, 30F, 22F, 18F)
                        .texOffs(0, 53).addBox(-11.4F, -15F, -1F, 23F, 30F, 18F)
                        .texOffs(444, 101).addBox(-1.5F, -36F, -1F, 3F, 23F, 17F),
                PartPose.offset(0F, -2F, 99.5F));
        root.addOrReplaceChild("link_9",
                CubeListBuilder.create()
                        .texOffs(390, 143).addBox(-13F, -9.36F, -1F, 26F, 19F, 18F)
                        .texOffs(122, 53).addBox(-9.88F, -13F, -1F, 20F, 26F, 18F)
                        .texOffs(280, 183).addBox(-1.5F, -28F, -1F, 3F, 17F, 17F),
                PartPose.offset(0F, -2F, 115F));
        root.addOrReplaceChild("link_10",
                CubeListBuilder.create()
                        .texOffs(320, 183).addBox(-11F, -7.92F, -1F, 22F, 16F, 18F)
                        .texOffs(0, 143).addBox(-8.36F, -11F, -1F, 17F, 22F, 18F)
                        .texOffs(400, 183).addBox(-1.5F, -26F, -1F, 3F, 17F, 17F),
                PartPose.offset(0F, -2F, 130.5F));
        root.addOrReplaceChild("link_11",
                CubeListBuilder.create()
                        .texOffs(300, 219).addBox(-9F, -6.48F, -1F, 18F, 13F, 18F)
                        .texOffs(0, 183).addBox(-6.84F, -9F, -1F, 14F, 18F, 18F)
                        .texOffs(456, 219).addBox(-1.5F, -19F, -1F, 3F, 12F, 17F),
                PartPose.offset(0F, -2F, 146F));
        root.addOrReplaceChild("link_12",
                CubeListBuilder.create()
                        .texOffs(0, 252).addBox(-7F, -5.04F, -1F, 14F, 10F, 18F)
                        .texOffs(242, 219).addBox(-5.32F, -7F, -1F, 11F, 14F, 18F)
                        .texOffs(64, 252).addBox(-1.5F, -16F, -1F, 3F, 11F, 17F),
                PartPose.offset(0F, -2F, 161.5F));
        root.addOrReplaceChild("link_13",
                CubeListBuilder.create()
                        .texOffs(314, 252).addBox(-5F, -3.6F, -1F, 10F, 7F, 18F)
                        .texOffs(104, 252).addBox(-3.8F, -5F, -1F, 8F, 10F, 18F)
                        .texOffs(370, 252).addBox(-1F, -11F, -1F, 2F, 8F, 17F),
                PartPose.offset(0F, -2F, 177F));
        PartDefinition link14 = root.addOrReplaceChild("link_14",
                CubeListBuilder.create()
                        .texOffs(0, 305).addBox(-3.5F, -2.52F, -1F, 7F, 5F, 18F)
                        .texOffs(408, 252).addBox(-2.66F, -3.5F, -1F, 5F, 7F, 18F)
                        .texOffs(50, 305).addBox(-1F, -7.5F, -1F, 2F, 6F, 17F),
                PartPose.offset(0F, -2F, 192.5F));
        link3.addOrReplaceChild("fin_3_left",
                CubeListBuilder.create()
                        .texOffs(0, 280).addBox(0F, -1F, -4F, 34F, 1F, 24F)
                        .texOffs(214, 328).addBox(0F, -2.4F, -5F, 30F, 4F, 5F),
                PartPose.offsetAndRotation(13.8F, 6F, 6F, 0F, -0.48869F, 0.41888F));
        link3.addOrReplaceChild("fin_3_right",
                CubeListBuilder.create()
                        .texOffs(116, 280).addBox(-34F, -1F, -4F, 34F, 1F, 24F)
                        .texOffs(214, 328).addBox(-30F, -2.4F, -5F, 30F, 4F, 5F),
                PartPose.offsetAndRotation(-13.8F, 6F, 6F, 0F, 0.48869F, -0.41888F));
        link8.addOrReplaceChild("fin_8_left",
                CubeListBuilder.create()
                        .texOffs(232, 305).addBox(0F, -1F, -4F, 24F, 1F, 18F)
                        .texOffs(284, 328).addBox(0F, -2.4F, -5F, 20F, 4F, 5F),
                PartPose.offsetAndRotation(13.8F, 6F, 6F, 0F, -0.48869F, 0.41888F));
        link8.addOrReplaceChild("fin_8_right",
                CubeListBuilder.create()
                        .texOffs(316, 305).addBox(-24F, -1F, -4F, 24F, 1F, 18F)
                        .texOffs(284, 328).addBox(-20F, -2.4F, -5F, 20F, 4F, 5F),
                PartPose.offsetAndRotation(-13.8F, 6F, 6F, 0F, 0.48869F, -0.41888F));
        link14.addOrReplaceChild("fluke",
                CubeListBuilder.create()
                        .texOffs(454, 252).addBox(-1F, -4F, -1F, 2F, 8F, 16F)
                        .texOffs(232, 280).addBox(0F, -0.6F, 2F, 20F, 1F, 24F)
                        .texOffs(320, 280).addBox(-20F, -0.6F, 2F, 20F, 1F, 24F),
                PartPose.offset(0F, 0F, 15F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(70, 143).addBox(-11F, -10F, -14F, 22F, 18F, 22F)
                        .texOffs(0, 219).addBox(-9.6F, -5F, -34F, 19F, 11F, 22F)
                        .texOffs(408, 280).addBox(-7.4F, -8F, -31F, 15F, 4F, 20F)
                        .texOffs(438, 305).addBox(-8.4F, -3.6F, -42F, 17F, 9F, 9F)
                        .texOffs(88, 305).addBox(-6F, -13F, -10F, 12F, 4F, 18F),
                PartPose.offset(0F, -2F, -34F));
        head.addOrReplaceChild("fangs",
                CubeListBuilder.create()
                        .texOffs(372, 219).addBox(-8F, 0F, -15.4F, 16F, 5F, 26F),
                PartPose.offset(0F, 5F, -26F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(64, 183).addBox(-9F, 0F, -27F, 18F, 6F, 30F)
                        .texOffs(124, 328).addBox(-7F, 1F, -35F, 14F, 5F, 9F),
                PartPose.offset(0F, 5F, -6F));
        jaw.addOrReplaceChild("teeth",
                CubeListBuilder.create()
                        .texOffs(82, 219).addBox(-7.4F, -4F, -34F, 15F, 5F, 28F),
                PartPose.offset(0F, 0F, 0F));
        jaw.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(156, 252).addBox(-3F, -1F, -24F, 6F, 1F, 26F),
                PartPose.offset(0F, -0.4F, -4F));
        head.addOrReplaceChild("brow_left",
                CubeListBuilder.create()
                        .texOffs(148, 305).addBox(-3F, -3F, -8F, 6F, 5F, 15F),
                PartPose.offsetAndRotation(9.6F, -6.6F, -13F, 0.10472F, -0.13963F, 0.20944F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(490, 252).addBox(-1F, -2F, -4F, 2F, 5F, 8F),
                PartPose.offset(10.8F, -3F, -13F));
        head.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(170, 328).addBox(-1F, 0F, -4.6F, 2F, 3F, 9F),
                PartPose.offset(11.4F, -5F, -13F));
        PartDefinition hornLeft = head.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(400, 305).addBox(-2.5F, -2.5F, -2F, 5F, 5F, 14F),
                PartPose.offsetAndRotation(8F, -9F, 2F, 0.48869F, 0.34907F, 0F));
        PartDefinition hornBLeft = hornLeft.addOrReplaceChild("horn_b_left",
                CubeListBuilder.create()
                        .texOffs(478, 280).addBox(-2F, -2F, -1F, 4F, 4F, 13F),
                PartPose.offsetAndRotation(0F, 0F, 11F, -0.38397F, -0.24435F, 0F));
        hornBLeft.addOrReplaceChild("horn_c_left",
                CubeListBuilder.create()
                        .texOffs(484, 101).addBox(-1F, -1F, -1F, 2F, 2F, 12F),
                PartPose.offsetAndRotation(0F, 0F, 11F, -0.45379F, -0.24435F, 0F));
        head.addOrReplaceChild("frill_left",
                CubeListBuilder.create()
                        .texOffs(478, 143).addBox(-0.5F, -9F, -1F, 1F, 20F, 14F),
                PartPose.offsetAndRotation(10F, 1F, 4F, 0F, 0.59341F, 0F));
        PartDefinition barb0Left = head.addOrReplaceChild("barb_0_left",
                CubeListBuilder.create()
                        .texOffs(0, 328).addBox(-1F, -1F, 0F, 2F, 2F, 14F),
                PartPose.offsetAndRotation(7.4F, 3F, -38F, -0.10472F, 0.41888F, 0F));
        barb0Left.addOrReplaceChild("barb_1_left",
                CubeListBuilder.create()
                        .texOffs(64, 328).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 13F, -0.10472F, -0.41888F, 0F));
        head.addOrReplaceChild("brow_right",
                CubeListBuilder.create()
                        .texOffs(190, 305).addBox(-3F, -3F, -8F, 6F, 5F, 15F),
                PartPose.offsetAndRotation(-9.6F, -6.6F, -13F, 0.10472F, 0.13963F, -0.20944F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(490, 305).addBox(-1F, -2F, -4F, 2F, 5F, 8F),
                PartPose.offset(-10.8F, -3F, -13F));
        head.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(192, 328).addBox(-1F, 0F, -4.6F, 2F, 3F, 9F),
                PartPose.offset(-11.4F, -5F, -13F));
        PartDefinition hornRight = head.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(400, 305).addBox(-2.5F, -2.5F, -2F, 5F, 5F, 14F),
                PartPose.offsetAndRotation(-8F, -9F, 2F, 0.48869F, -0.34907F, 0F));
        PartDefinition hornBRight = hornRight.addOrReplaceChild("horn_b_right",
                CubeListBuilder.create()
                        .texOffs(478, 280).addBox(-2F, -2F, -1F, 4F, 4F, 13F),
                PartPose.offsetAndRotation(0F, 0F, 11F, -0.38397F, 0.24435F, 0F));
        hornBRight.addOrReplaceChild("horn_c_right",
                CubeListBuilder.create()
                        .texOffs(484, 101).addBox(-1F, -1F, -1F, 2F, 2F, 12F),
                PartPose.offsetAndRotation(0F, 0F, 11F, -0.45379F, 0.24435F, 0F));
        head.addOrReplaceChild("frill_right",
                CubeListBuilder.create()
                        .texOffs(440, 183).addBox(-0.5F, -9F, -1F, 1F, 20F, 14F),
                PartPose.offsetAndRotation(-10F, 1F, 4F, 0F, -0.59341F, 0F));
        PartDefinition barb0Right = head.addOrReplaceChild("barb_0_right",
                CubeListBuilder.create()
                        .texOffs(32, 328).addBox(-1F, -1F, 0F, 2F, 2F, 14F),
                PartPose.offsetAndRotation(-7.4F, 3F, -38F, -0.10472F, -0.41888F, 0F));
        barb0Right.addOrReplaceChild("barb_1_right",
                CubeListBuilder.create()
                        .texOffs(94, 328).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 13F, -0.10472F, 0.41888F, 0F));
        PartDefinition hook = jaw.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(496, 219).addBox(-2F, -1F, -1F, 2F, 9F, 2F)
                        .texOffs(334, 328).addBox(-2F, 7F, -1F, 2F, 2F, 7F)
                        .texOffs(504, 219).addBox(-2F, 3F, 5F, 2F, 5F, 2F),
                PartPose.offset(-9F, 2F, -20F));
        hook.addOrReplaceChild("line",
                CubeListBuilder.create()
                        .texOffs(220, 252).addBox(-0.5F, -1F, 0F, 1F, 1F, 26F),
                PartPose.offsetAndRotation(-1F, -1F, 0F, 0.10472F, -0.24435F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
