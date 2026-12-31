// Written by tools/sculpt.py from tools/creatures/the_lid.py. Change that, not this.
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

/** Not for standing on. */
public class TheLidModel extends EntityModel<LivingEntityRenderState> {
    public TheLidModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("rim",
                CubeListBuilder.create()
                        .texOffs(24, 38).addBox(-13F, -0.5F, -13F, 26F, 1F, 2F)
                        .texOffs(0, 42).addBox(-16F, -0.5F, -11F, 32F, 1F, 2F)
                        .texOffs(0, 45).addBox(-20F, -0.5F, -9F, 40F, 1F, 2F)
                        .texOffs(0, 48).addBox(-20F, -0.5F, -7F, 40F, 1F, 2F)
                        .texOffs(0, 51).addBox(-22F, -0.5F, -5F, 44F, 1F, 2F)
                        .texOffs(0, 54).addBox(-24F, -0.5F, -3F, 48F, 1F, 2F)
                        .texOffs(0, 57).addBox(-23F, -0.5F, -1F, 46F, 1F, 2F)
                        .texOffs(0, 60).addBox(-24F, -0.5F, 1F, 48F, 1F, 2F)
                        .texOffs(0, 63).addBox(-22F, -0.5F, 3F, 44F, 1F, 2F)
                        .texOffs(0, 66).addBox(-22F, -0.5F, 5F, 44F, 1F, 2F)
                        .texOffs(0, 69).addBox(-20F, -0.5F, 7F, 40F, 1F, 2F)
                        .texOffs(0, 72).addBox(-17F, -0.5F, 9F, 34F, 1F, 2F)
                        .texOffs(0, 75).addBox(-15F, -0.5F, 11F, 30F, 1F, 2F)
                        .texOffs(80, 38).addBox(-10F, -0.5F, 13F, 20F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition eye = body.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(68, 42).addBox(-9F, -0.75F, -8F, 18F, 1F, 2F)
                        .texOffs(72, 72).addBox(-13F, -0.75F, -6F, 26F, 1F, 2F)
                        .texOffs(0, 78).addBox(-16F, -0.75F, -4F, 32F, 1F, 2F)
                        .texOffs(0, 81).addBox(-19F, -0.75F, -2F, 38F, 1F, 2F)
                        .texOffs(0, 84).addBox(-20F, -0.75F, 0F, 40F, 1F, 2F)
                        .texOffs(0, 87).addBox(-19F, -0.75F, 2F, 38F, 1F, 2F)
                        .texOffs(0, 90).addBox(-18F, -0.75F, 4F, 36F, 1F, 2F)
                        .texOffs(0, 93).addBox(-17F, -0.75F, 6F, 34F, 1F, 2F)
                        .texOffs(64, 75).addBox(-14F, -0.75F, 8F, 28F, 1F, 2F)
                        .texOffs(84, 45).addBox(-10F, -0.75F, 10F, 20F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        eye.addOrReplaceChild("iris",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-9F, 0F, -8F, 18F, 1F, 18F),
                PartPose.offset(0F, -1.1F, 0F));
        body.addOrReplaceChild("lower",
                CubeListBuilder.create()
                        .texOffs(36, 27).addBox(-20F, -1.6F, -4F, 4F, 2F, 3F)
                        .texOffs(50, 27).addBox(-16F, -1.6F, -7F, 4F, 2F, 3F)
                        .texOffs(64, 27).addBox(-12F, -1.6F, -9.5F, 4F, 2F, 3F)
                        .texOffs(78, 27).addBox(-8F, -1.6F, -10.5F, 4F, 2F, 3F)
                        .texOffs(92, 27).addBox(-4F, -1.6F, -11.5F, 4F, 2F, 3F)
                        .texOffs(106, 27).addBox(0F, -1.6F, -11.5F, 4F, 2F, 3F)
                        .texOffs(0, 33).addBox(4F, -1.6F, -10.5F, 4F, 2F, 3F)
                        .texOffs(14, 33).addBox(8F, -1.6F, -9.5F, 4F, 2F, 3F)
                        .texOffs(28, 33).addBox(12F, -1.6F, -7F, 4F, 2F, 3F)
                        .texOffs(42, 33).addBox(16F, -1.6F, -4F, 4F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition upper = body.addOrReplaceChild("upper",
                CubeListBuilder.create()
                        .texOffs(84, 48).addBox(-9F, -2F, -20F, 18F, 1F, 2F)
                        .texOffs(68, 78).addBox(-13F, -2F, -18F, 26F, 1F, 2F)
                        .texOffs(0, 96).addBox(-16F, -2F, -16F, 32F, 1F, 2F)
                        .texOffs(80, 81).addBox(-11F, -3F, -16F, 22F, 1F, 2F)
                        .texOffs(0, 99).addBox(-19F, -2F, -14F, 38F, 1F, 2F)
                        .texOffs(68, 96).addBox(-14F, -3F, -14F, 28F, 1F, 2F)
                        .texOffs(92, 51).addBox(-8F, -4F, -14F, 16F, 1F, 2F)
                        .texOffs(0, 102).addBox(-20F, -2F, -12F, 40F, 1F, 2F)
                        .texOffs(0, 105).addBox(-15F, -3F, -12F, 30F, 1F, 2F)
                        .texOffs(84, 69).addBox(-9F, -4F, -12F, 18F, 1F, 2F)
                        .texOffs(0, 108).addBox(-19F, -2F, -10F, 38F, 1F, 2F)
                        .texOffs(64, 105).addBox(-14F, -3F, -10F, 28F, 1F, 2F)
                        .texOffs(92, 63).addBox(-8F, -4F, -10F, 16F, 1F, 2F)
                        .texOffs(0, 111).addBox(-18F, -2F, -8F, 36F, 1F, 2F)
                        .texOffs(72, 93).addBox(-13F, -3F, -8F, 26F, 1F, 2F)
                        .texOffs(96, 57).addBox(-7F, -4F, -8F, 14F, 1F, 2F)
                        .texOffs(0, 114).addBox(-17F, -2F, -6F, 34F, 1F, 2F)
                        .texOffs(76, 90).addBox(-12F, -3F, -6F, 24F, 1F, 2F)
                        .texOffs(0, 117).addBox(-14F, -2F, -4F, 28F, 1F, 2F)
                        .texOffs(84, 84).addBox(-9F, -3F, -4F, 18F, 1F, 2F)
                        .texOffs(80, 87).addBox(-10F, -2F, -2F, 20F, 1F, 2F),
                PartPose.offset(0F, 0F, 12F));
        body.addOrReplaceChild("fold",
                CubeListBuilder.create()
                        .texOffs(56, 33).addBox(-11F, -2.6F, -1F, 22F, 3F, 2F, new CubeDeformation(0.12F))
                        .texOffs(0, 38).addBox(-15F, -2F, -2.5F, 4F, 2F, 2F, new CubeDeformation(0.17F))
                        .texOffs(12, 38).addBox(11F, -2F, -2.5F, 4F, 2F, 2F, new CubeDeformation(0.17F)),
                PartPose.offset(0F, 0F, 12F));
        upper.addOrReplaceChild("bulge",
                CubeListBuilder.create()
                        .texOffs(28, 19).addBox(-7F, -0.4F, -3F, 14F, 1F, 6F)
                        .texOffs(72, 0).addBox(-5F, -0.45F, -5F, 10F, 1F, 10F)
                        .texOffs(0, 19).addBox(-3.5F, -0.95F, -3.5F, 7F, 1F, 7F),
                PartPose.offset(0F, -3.6F, -9F));
        PartDefinition lash = body.addOrReplaceChild("lash",
                CubeListBuilder.create(),
                PartPose.offset(0F, -1.4F, 0F));
        lash.addOrReplaceChild("lash_0",
                CubeListBuilder.create()
                        .texOffs(104, 33).addBox(-0.5F, -0.6F, -4F, 1F, 1F, 4F)
                        .texOffs(122, 19).addBox(-0.9F, -0.2F, -6F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-17F, 0F, -2.9975F, 0.20944F, 0.62308F, 0F));
        lash.addOrReplaceChild("lash_1",
                CubeListBuilder.create()
                        .texOffs(110, 19).addBox(-0.5F, -0.6F, -5F, 1F, 1F, 5F)
                        .texOffs(120, 27).addBox(-0.1F, -0.2F, -7F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-13F, 0F, -5.6975F, 0.20944F, 0.47647F, 0F));
        lash.addOrReplaceChild("lash_2",
                CubeListBuilder.create()
                        .texOffs(68, 19).addBox(-0.5F, -0.6F, -6F, 1F, 1F, 6F)
                        .texOffs(108, 42).addBox(-0.9F, -0.2F, -8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-9F, 0F, -7.6775F, 0.20944F, 0.32987F, 0F));
        lash.addOrReplaceChild("lash_3",
                CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-0.5F, -0.6F, -5F, 1F, 1F, 5F)
                        .texOffs(114, 42).addBox(-0.1F, -0.2F, -7F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-5F, 0F, -8.9375F, 0.20944F, 0.18326F, 0F));
        lash.addOrReplaceChild("lash_4",
                CubeListBuilder.create()
                        .texOffs(82, 19).addBox(-0.5F, -0.6F, -6F, 1F, 1F, 6F)
                        .texOffs(120, 42).addBox(-0.9F, -0.2F, -8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-1.5F, 0F, -9.44937F, 0.20944F, 0.054978F, 0F));
        lash.addOrReplaceChild("lash_5",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-0.5F, -0.6F, -7F, 1F, 1F, 7F)
                        .texOffs(100, 54).addBox(-0.1F, -0.2F, -9F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(2F, 0F, -9.41F, 0.20944F, -0.073304F, 0F));
        lash.addOrReplaceChild("lash_6",
                CubeListBuilder.create()
                        .texOffs(12, 27).addBox(-0.5F, -0.6F, -5F, 1F, 1F, 5F)
                        .texOffs(106, 54).addBox(-0.9F, -0.2F, -7F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(6F, 0F, -8.69F, 0.20944F, -0.21991F, 0F));
        lash.addOrReplaceChild("lash_7",
                CubeListBuilder.create()
                        .texOffs(24, 27).addBox(-0.5F, -0.6F, -5F, 1F, 1F, 5F)
                        .texOffs(112, 54).addBox(-0.1F, -0.2F, -7F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(10F, 0F, -7.25F, 0.20944F, -0.36652F, 0F));
        lash.addOrReplaceChild("lash_8",
                CubeListBuilder.create()
                        .texOffs(96, 19).addBox(-0.5F, -0.6F, -6F, 1F, 1F, 6F)
                        .texOffs(118, 54).addBox(-0.9F, -0.2F, -8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(14F, 0F, -5.09F, 0.20944F, -0.51313F, 0F));
        lash.addOrReplaceChild("lash_9",
                CubeListBuilder.create()
                        .texOffs(114, 33).addBox(-0.5F, -0.6F, -4F, 1F, 1F, 4F)
                        .texOffs(100, 60).addBox(-0.1F, -0.2F, -6F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(17.5F, 0F, -2.60938F, 0.20944F, -0.64141F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
