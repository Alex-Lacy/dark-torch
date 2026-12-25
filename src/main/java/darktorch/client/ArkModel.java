// Written by tools/sculpt.py from tools/creatures/vessels.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Eight places, and a window for each. */
public class ArkModel extends EntityModel<LivingEntityRenderState> {
    public ArkModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition ark = root.addOrReplaceChild("ark",
                CubeListBuilder.create()
                        .texOffs(100, 53).addBox(-17F, -5F, -20F, 34F, 5F, 40F)
                        .texOffs(0, 0).addBox(-21F, -14F, -22F, 42F, 9F, 44F)
                        .texOffs(310, 0).addBox(-22F, -16F, -23F, 44F, 2F, 46F)
                        .texOffs(172, 0).addBox(-16.5F, -32F, -18F, 33F, 16F, 36F)
                        .texOffs(134, 100).addBox(-2F, -1.2F, -21F, 4F, 2F, 42F)
                        .texOffs(262, 182).addBox(-22F, -18F, -23F, 11F, 2F, 9F)
                        .texOffs(302, 182).addBox(11F, -18F, -23F, 11F, 2F, 9F)
                        .texOffs(448, 182).addBox(-22F, -20F, -23F, 11F, 2F, 4F)
                        .texOffs(478, 182).addBox(11F, -20F, -23F, 11F, 2F, 4F)
                        .texOffs(342, 182).addBox(-22F, -18F, 14F, 44F, 2F, 9F)
                        .texOffs(0, 219).addBox(-22F, -20F, 19F, 44F, 2F, 4F),
                PartPose.offset(0F, 24F, 0F));
        ark.addOrReplaceChild("stern_post",
                CubeListBuilder.create()
                        .texOffs(490, 0).addBox(-1.5F, -20F, 0F, 3F, 20F, 3F),
                PartPose.offset(0F, 0F, 21F));
        ark.addOrReplaceChild("corner_0",
                CubeListBuilder.create()
                        .texOffs(492, 53).addBox(0F, 0F, 0F, 2F, 16F, 2F),
                PartPose.offset(-17.2F, -32F, -18.7F));
        ark.addOrReplaceChild("corner_1",
                CubeListBuilder.create()
                        .texOffs(500, 53).addBox(0F, 0F, 0F, 2F, 16F, 2F),
                PartPose.offset(15.2F, -32F, -18.7F));
        ark.addOrReplaceChild("corner_2",
                CubeListBuilder.create()
                        .texOffs(470, 145).addBox(0F, 0F, 0F, 2F, 16F, 2F),
                PartPose.offset(-17.2F, -32F, 16.7F));
        ark.addOrReplaceChild("corner_3",
                CubeListBuilder.create()
                        .texOffs(478, 145).addBox(0F, 0F, 0F, 2F, 16F, 2F),
                PartPose.offset(15.2F, -32F, 16.7F));
        ark.addOrReplaceChild("gable_0",
                CubeListBuilder.create()
                        .texOffs(0, 145).addBox(-15F, 0F, -17F, 30F, 3F, 34F),
                PartPose.offset(0F, -34.6F, 0F));
        ark.addOrReplaceChild("gable_1",
                CubeListBuilder.create()
                        .texOffs(128, 145).addBox(-12F, 0F, -17F, 24F, 3F, 34F),
                PartPose.offset(0F, -37.2F, 0F));
        ark.addOrReplaceChild("gable_2",
                CubeListBuilder.create()
                        .texOffs(244, 145).addBox(-9F, 0F, -17F, 18F, 3F, 34F),
                PartPose.offset(0F, -39.8F, 0F));
        ark.addOrReplaceChild("gable_3",
                CubeListBuilder.create()
                        .texOffs(348, 145).addBox(-6F, 0F, -17F, 12F, 3F, 34F),
                PartPose.offset(0F, -42.4F, 0F));
        ark.addOrReplaceChild("gable_4",
                CubeListBuilder.create()
                        .texOffs(0, 182).addBox(-3F, 0F, -17F, 6F, 3F, 34F),
                PartPose.offset(0F, -45F, 0F));
        ark.addOrReplaceChild("roof_left",
                CubeListBuilder.create()
                        .texOffs(248, 53).addBox(0F, -0.6F, -21F, 25F, 3F, 42F)
                        .texOffs(226, 100).addBox(0F, 2F, -20F, 24F, 1F, 40F),
                PartPose.offsetAndRotation(0F, -47.6F, 0F, 0F, 0F, 0.69813F));
        ark.addOrReplaceChild("roof_right",
                CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-25F, -0.6F, -21F, 25F, 3F, 42F)
                        .texOffs(354, 100).addBox(-24F, 2F, -20F, 24F, 1F, 40F),
                PartPose.offsetAndRotation(0F, -47.6F, 0F, 0F, 0F, -0.69813F));
        ark.addOrReplaceChild("ridge",
                CubeListBuilder.create()
                        .texOffs(0, 53).addBox(-3F, 0F, -22F, 6F, 3F, 44F)
                        .texOffs(382, 53).addBox(-4F, 1.8F, -21.5F, 8F, 2F, 43F),
                PartPose.offset(0F, -48.6F, 0F));
        PartDefinition doorway = ark.addOrReplaceChild("doorway",
                CubeListBuilder.create()
                        .texOffs(502, 0).addBox(-9F, -20F, -0.6F, 2F, 20F, 2F)
                        .texOffs(484, 53).addBox(7F, -20F, -0.6F, 2F, 20F, 2F)
                        .texOffs(96, 219).addBox(-10F, -22F, -1F, 20F, 2F, 3F)
                        .texOffs(482, 100).addBox(-7F, -20F, -0.2F, 14F, 20F, 1F),
                PartPose.offset(0F, 0F, -22.1F));
        doorway.addOrReplaceChild("lantern",
                CubeListBuilder.create()
                        .texOffs(508, 53).addBox(-0.5F, 0F, -0.5F, 1F, 1F, 1F)
                        .texOffs(504, 145).addBox(-1F, 1F, -1F, 2F, 3F, 2F),
                PartPose.offset(0F, -20F, -1.4F));
        ark.addOrReplaceChild("door",
                CubeListBuilder.create()
                        .texOffs(440, 145).addBox(-7F, -19F, -1F, 14F, 19F, 1F)
                        .texOffs(142, 219).addBox(-7F, -16F, -1.4F, 14F, 2F, 1F)
                        .texOffs(172, 219).addBox(-7F, -5F, -1.4F, 14F, 2F, 1F),
                PartPose.offset(0F, -1F, -23F));
        PartDefinition window0 = ark.addOrReplaceChild("window_0",
                CubeListBuilder.create()
                        .texOffs(486, 145).addBox(-0.6F, -4F, -4F, 1F, 8F, 8F),
                PartPose.offset(16.5F, -25F, -12.6F));
        window0.addOrReplaceChild("walks_0",
                CubeListBuilder.create()
                        .texOffs(206, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window0.addOrReplaceChild("stands_0",
                CubeListBuilder.create()
                        .texOffs(220, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window0.addOrReplaceChild("crawls_0",
                CubeListBuilder.create()
                        .texOffs(234, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window0.addOrReplaceChild("flies_0",
                CubeListBuilder.create()
                        .texOffs(248, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        PartDefinition window1 = ark.addOrReplaceChild("window_1",
                CubeListBuilder.create()
                        .texOffs(80, 182).addBox(-0.4F, -4F, -4F, 1F, 8F, 8F),
                PartPose.offset(-16.5F, -25F, -12.6F));
        window1.addOrReplaceChild("walks_1",
                CubeListBuilder.create()
                        .texOffs(206, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window1.addOrReplaceChild("stands_1",
                CubeListBuilder.create()
                        .texOffs(220, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window1.addOrReplaceChild("crawls_1",
                CubeListBuilder.create()
                        .texOffs(234, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window1.addOrReplaceChild("flies_1",
                CubeListBuilder.create()
                        .texOffs(248, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        PartDefinition window2 = ark.addOrReplaceChild("window_2",
                CubeListBuilder.create()
                        .texOffs(98, 182).addBox(-0.6F, -4F, -4F, 1F, 8F, 8F),
                PartPose.offset(16.5F, -25F, -4.2F));
        window2.addOrReplaceChild("walks_2",
                CubeListBuilder.create()
                        .texOffs(206, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window2.addOrReplaceChild("stands_2",
                CubeListBuilder.create()
                        .texOffs(220, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window2.addOrReplaceChild("crawls_2",
                CubeListBuilder.create()
                        .texOffs(234, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window2.addOrReplaceChild("flies_2",
                CubeListBuilder.create()
                        .texOffs(248, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        PartDefinition window3 = ark.addOrReplaceChild("window_3",
                CubeListBuilder.create()
                        .texOffs(116, 182).addBox(-0.4F, -4F, -4F, 1F, 8F, 8F),
                PartPose.offset(-16.5F, -25F, -4.2F));
        window3.addOrReplaceChild("walks_3",
                CubeListBuilder.create()
                        .texOffs(206, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window3.addOrReplaceChild("stands_3",
                CubeListBuilder.create()
                        .texOffs(220, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window3.addOrReplaceChild("crawls_3",
                CubeListBuilder.create()
                        .texOffs(234, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window3.addOrReplaceChild("flies_3",
                CubeListBuilder.create()
                        .texOffs(248, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        PartDefinition window4 = ark.addOrReplaceChild("window_4",
                CubeListBuilder.create()
                        .texOffs(134, 182).addBox(-0.6F, -4F, -4F, 1F, 8F, 8F),
                PartPose.offset(16.5F, -25F, 4.2F));
        window4.addOrReplaceChild("walks_4",
                CubeListBuilder.create()
                        .texOffs(206, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window4.addOrReplaceChild("stands_4",
                CubeListBuilder.create()
                        .texOffs(220, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window4.addOrReplaceChild("crawls_4",
                CubeListBuilder.create()
                        .texOffs(234, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window4.addOrReplaceChild("flies_4",
                CubeListBuilder.create()
                        .texOffs(248, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        PartDefinition window5 = ark.addOrReplaceChild("window_5",
                CubeListBuilder.create()
                        .texOffs(152, 182).addBox(-0.4F, -4F, -4F, 1F, 8F, 8F),
                PartPose.offset(-16.5F, -25F, 4.2F));
        window5.addOrReplaceChild("walks_5",
                CubeListBuilder.create()
                        .texOffs(206, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window5.addOrReplaceChild("stands_5",
                CubeListBuilder.create()
                        .texOffs(220, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window5.addOrReplaceChild("crawls_5",
                CubeListBuilder.create()
                        .texOffs(234, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window5.addOrReplaceChild("flies_5",
                CubeListBuilder.create()
                        .texOffs(248, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        PartDefinition window6 = ark.addOrReplaceChild("window_6",
                CubeListBuilder.create()
                        .texOffs(170, 182).addBox(-0.6F, -4F, -4F, 1F, 8F, 8F),
                PartPose.offset(16.5F, -25F, 12.6F));
        window6.addOrReplaceChild("walks_6",
                CubeListBuilder.create()
                        .texOffs(206, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window6.addOrReplaceChild("stands_6",
                CubeListBuilder.create()
                        .texOffs(220, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window6.addOrReplaceChild("crawls_6",
                CubeListBuilder.create()
                        .texOffs(234, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        window6.addOrReplaceChild("flies_6",
                CubeListBuilder.create()
                        .texOffs(248, 182).addBox(-0.8F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(0.5F, 0F, 0F));
        PartDefinition window7 = ark.addOrReplaceChild("window_7",
                CubeListBuilder.create()
                        .texOffs(188, 182).addBox(-0.4F, -4F, -4F, 1F, 8F, 8F),
                PartPose.offset(-16.5F, -25F, 12.6F));
        window7.addOrReplaceChild("walks_7",
                CubeListBuilder.create()
                        .texOffs(206, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window7.addOrReplaceChild("stands_7",
                CubeListBuilder.create()
                        .texOffs(220, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window7.addOrReplaceChild("crawls_7",
                CubeListBuilder.create()
                        .texOffs(234, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        window7.addOrReplaceChild("flies_7",
                CubeListBuilder.create()
                        .texOffs(248, 182).addBox(-0.2F, -3F, -3F, 1F, 6F, 6F),
                PartPose.offset(-0.5F, 0F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
