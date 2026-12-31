// Written by tools/sculpt.py from tools/creatures/garden_yard_castle.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Wet sand, patted up. Nobody minds when it goes. */
public class YardCastleModel extends EntityModel<LivingEntityRenderState> {
    public YardCastleModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition sand = body.addOrReplaceChild("sand",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        sand.addOrReplaceChild("castle_1",
                CubeListBuilder.create()
                        .texOffs(44, 46).addBox(-5F, -2F, -4F, 10F, 2F, 8F)
                        .texOffs(76, 32).addBox(-4F, -2F, -5F, 8F, 2F, 10F, new CubeDeformation(-0.04F))
                        .texOffs(80, 46).addBox(-3.4F, -4F, -2.6F, 6F, 2F, 6F)
                        .texOffs(48, 58).addBox(-1.6F, -5F, -1.4F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.24435F, 0F));
        sand.addOrReplaceChild("castle_2",
                CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-6F, -2F, -5F, 12F, 2F, 10F)
                        .texOffs(60, 17).addBox(-5F, -2F, -6F, 10F, 2F, 12F, new CubeDeformation(-0.04F))
                        .texOffs(0, 32).addBox(-3.5F, -9F, -3.5F, 7F, 7F, 7F)
                        .texOffs(104, 46).addBox(-3.5F, -11.4F, -3.5F, 2F, 3F, 2F, new CubeDeformation(0.04F))
                        .texOffs(112, 46).addBox(-3.5F, -11.4F, 1.5F, 2F, 3F, 2F, new CubeDeformation(0.04F))
                        .texOffs(120, 46).addBox(1.5F, -11.4F, -3.5F, 2F, 3F, 2F, new CubeDeformation(0.04F))
                        .texOffs(0, 58).addBox(1.5F, -11.4F, 1.5F, 2F, 3F, 2F, new CubeDeformation(0.04F))
                        .texOffs(60, 58).addBox(-1F, -5F, -3.7F, 2F, 3F, 1F)
                        .texOffs(84, 63).addBox(-0.5F, -8F, -3.7F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.17453F, 0F));
        PartDefinition castle3 = sand.addOrReplaceChild("castle_3",
                CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-8F, -1.5F, -7F, 16F, 1F, 14F, new CubeDeformation(0.5F))
                        .texOffs(0, 0).addBox(-7F, -1.5F, -8F, 14F, 1F, 16F, new CubeDeformation(0.46F))
                        .texOffs(60, 0).addBox(-5.5F, -6F, -5.5F, 11F, 5F, 11F)
                        .texOffs(8, 58).addBox(-1.5F, -5F, -5.8F, 3F, 4F, 1F)
                        .texOffs(104, 0).addBox(-3F, -13F, -2F, 6F, 8F, 6F)
                        .texOffs(16, 58).addBox(-3F, -15.4F, -2F, 2F, 3F, 2F, new CubeDeformation(0.04F))
                        .texOffs(24, 58).addBox(-3F, -15.4F, 2F, 2F, 3F, 2F, new CubeDeformation(0.04F))
                        .texOffs(32, 58).addBox(1F, -15.4F, -2F, 2F, 3F, 2F, new CubeDeformation(0.04F))
                        .texOffs(40, 58).addBox(1F, -15.4F, 2F, 2F, 3F, 2F, new CubeDeformation(0.04F))
                        .texOffs(124, 17).addBox(-0.5F, -11F, -2.3F, 1F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        castle3.addOrReplaceChild("turret_0",
                CubeListBuilder.create()
                        .texOffs(44, 32).addBox(-2F, -9F, -2F, 4F, 9F, 4F)
                        .texOffs(124, 32).addBox(-2F, -10.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(66, 58).addBox(-2F, -10.4F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(70, 58).addBox(-2F, -10.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(74, 58).addBox(-0.5F, -10.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(78, 58).addBox(-0.5F, -10.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(82, 58).addBox(1F, -10.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(86, 58).addBox(1F, -10.4F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(90, 58).addBox(1F, -10.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-5F, 0F, -5F, 0F, 0F, 0.05236F));
        castle3.addOrReplaceChild("turret_1",
                CubeListBuilder.create()
                        .texOffs(104, 17).addBox(-2F, -10F, -2F, 4F, 10F, 4F)
                        .texOffs(94, 58).addBox(-2F, -11.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(98, 58).addBox(-2F, -11.4F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(102, 58).addBox(-2F, -11.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(106, 58).addBox(-0.5F, -11.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(110, 58).addBox(-0.5F, -11.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(114, 58).addBox(1F, -11.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(118, 58).addBox(1F, -11.4F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(122, 58).addBox(1F, -11.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-5F, 0F, 5F, 0F, 0F, -0.034907F));
        castle3.addOrReplaceChild("turret_2",
                CubeListBuilder.create()
                        .texOffs(60, 32).addBox(-2F, -9F, -2F, 4F, 9F, 4F)
                        .texOffs(0, 63).addBox(-2F, -10.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(4, 63).addBox(-2F, -10.4F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(8, 63).addBox(-2F, -10.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(12, 63).addBox(-0.5F, -10.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(16, 63).addBox(-0.5F, -10.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(20, 63).addBox(1F, -10.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(24, 63).addBox(1F, -10.4F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(28, 63).addBox(1F, -10.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(5F, 0F, -5F, 0F, 0F, 0.034907F));
        castle3.addOrReplaceChild("turret_3",
                CubeListBuilder.create()
                        .texOffs(28, 32).addBox(-2F, -10F, -2F, 4F, 10F, 4F)
                        .texOffs(32, 63).addBox(-2F, -11.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(36, 63).addBox(-2F, -11.4F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(40, 63).addBox(-2F, -11.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(44, 63).addBox(-0.5F, -11.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(48, 63).addBox(-0.5F, -11.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(52, 63).addBox(1F, -11.4F, -2F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(56, 63).addBox(1F, -11.4F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F))
                        .texOffs(60, 63).addBox(1F, -11.4F, 1F, 1F, 2F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(5F, 0F, 5F, 0F, 0F, -0.05236F));
        PartDefinition flag = body.addOrReplaceChild("flag",
                CubeListBuilder.create()
                        .texOffs(120, 17).addBox(-0.5F, -12F, -0.5F, 1F, 13F, 1F),
                PartPose.offsetAndRotation(0F, -13F, 1F, 0F, -0.41888F, 0.069813F));
        PartDefinition flagCloth = flag.addOrReplaceChild("flag_cloth",
                CubeListBuilder.create()
                        .texOffs(112, 32).addBox(0F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offset(0.4F, -11.4F, 0F));
        flagCloth.addOrReplaceChild("flag_end",
                CubeListBuilder.create()
                        .texOffs(64, 63).addBox(-0.1F, 0.6F, -0.5F, 4F, 2F, 1F, new CubeDeformation(-0.03F))
                        .texOffs(74, 63).addBox(-0.1F, 3.4F, -0.5F, 4F, 2F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0F, 0.97738F, 0.10472F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
