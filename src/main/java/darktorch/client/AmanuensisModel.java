package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AmanuensisModel extends EntityModel<LivingEntityRenderState> {
    public AmanuensisModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition desk = root.addOrReplaceChild("desk", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-64.0F, -20.0F, -25.0F, 128.0F, 5.0F, 50.0F)
            .texOffs(0, 55).addBox(-63.0F, -16.0F, -24.0F, 126.0F, 2.0F, 48.0F)
            .texOffs(0, 105).addBox(-57.0F, -15.0F, -20.0F, 114.0F, 15.0F, 39.0F)
            .texOffs(348, 92).addBox(-21.0F, -21.0F, -26.0F, 42.0F, 1.0F, 28.0F)
            .texOffs(304, 216).addBox(-21.0F, -20.0F, -27.0F, 42.0F, 19.0F, 1.0F)
            .texOffs(380, 333).addBox(-59.0F, -14.0F, -22.0F, 28.0F, 12.0F, 4.0F)
            .texOffs(438, 396).addBox(-49.0F, -11.0F, -23.0F, 8.0F, 4.0F, 2.0F)
            .texOffs(348, 89).addBox(-46.0F, -10.0F, -23.4F, 2.0F, 2.0F, 1.0F)
            .texOffs(0, 159).addBox(-63.2F, -14.5F, -23.0F, 6.0F, 14.0F, 45.0F)
            .texOffs(388, 253).addBox(-63.5F, -4.1F, -23.5F, 7.0F, 4.0F, 46.0F)
            .texOffs(400, 169).addBox(-28.0F, -14.4F, -22.4F, 8.0F, 14.0F, 42.0F)
            .texOffs(0, 218).addBox(-28.5F, -5.1F, -23.0F, 9.0F, 5.0F, 43.0F)
            .texOffs(444, 333).addBox(31.0F, -14.0F, -22.0F, 28.0F, 12.0F, 4.0F)
            .texOffs(0, 406).addBox(41.0F, -11.0F, -23.0F, 8.0F, 4.0F, 2.0F)
            .texOffs(198, 223).addBox(44.0F, -10.0F, -23.4F, 2.0F, 2.0F, 1.0F)
            .texOffs(102, 159).addBox(56.8F, -14.5F, -23.0F, 6.0F, 14.0F, 45.0F)
            .texOffs(0, 266).addBox(56.5F, -4.1F, -23.5F, 7.0F, 4.0F, 46.0F)
            .texOffs(204, 216).addBox(20.0F, -14.4F, -22.4F, 8.0F, 14.0F, 42.0F)
            .texOffs(106, 272).addBox(19.5F, -5.1F, -23.0F, 9.0F, 5.0F, 43.0F)
            .texOffs(60, 387).addBox(-54.0F, -28.0F, -20.0F, 12.0F, 8.0F, 11.0F)
            .texOffs(474, 242).addBox(-53.0F, -30.0F, -19.0F, 10.0F, 2.0F, 9.0F)
            .texOffs(380, 372).addBox(-51.0F, -30.3F, -17.0F, 6.0F, 1.0F, 5.0F)
            .texOffs(0, 436).addBox(-59.0F, -24.0F, 3.0F, 15.0F, 4.0F, 15.0F)
            .texOffs(488, 92).addBox(-54.0F, -43.0F, 8.0F, 5.0F, 19.0F, 5.0F)
            .texOffs(0, 414).addBox(-59.5F, -45.0F, 2.5F, 16.0F, 2.0F, 16.0F)
            .texOffs(468, 379).addBox(-57.0F, -59.0F, 5.0F, 11.0F, 14.0F, 11.0F)
            .texOffs(0, 384).addBox(-59.0F, -61.0F, 3.0F, 15.0F, 2.0F, 15.0F)
            .texOffs(328, 336).addBox(-56.0F, -64.0F, 6.0F, 9.0F, 3.0F, 9.0F)
            .texOffs(280, 328).addBox(-53.0F, -67.0F, 9.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(348, 55).addBox(-58.0F, -59.2F, 4.0F, 2.0F, 15.0F, 2.0F)
            .texOffs(348, 72).addBox(-47.0F, -59.2F, 4.0F, 2.0F, 15.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition ledger0 = desk.addOrReplaceChild("ledger0", CubeListBuilder.create()
            .texOffs(386, 303).addBox(-9.0F, -4.0F, -13.0F, 18.0F, 4.0F, 26.0F)
            .texOffs(0, 316).addBox(-10.0F, -5.0F, -14.0F, 20.0F, 1.0F, 28.0F)
            .texOffs(322, 372).addBox(8.5F, -4.8F, -13.5F, 2.0F, 5.0F, 27.0F),
            PartPose.offsetAndRotation(51.0F, -20.0F, 0.0F, 0.0F, 0.20944F, 0.0F));

        PartDefinition ledger1 = desk.addOrReplaceChild("ledger1", CubeListBuilder.create()
            .texOffs(292, 306).addBox(-9.0F, -4.0F, -13.0F, 18.0F, 4.0F, 26.0F)
            .texOffs(96, 320).addBox(-10.0F, -5.0F, -14.0F, 20.0F, 1.0F, 28.0F)
            .texOffs(380, 382).addBox(8.5F, -4.8F, -13.5F, 2.0F, 5.0F, 27.0F),
            PartPose.offsetAndRotation(51.0F, -25.0F, 0.0F, 0.0F, -0.017453F, 0.0F));

        PartDefinition ledger2 = desk.addOrReplaceChild("ledger2", CubeListBuilder.create()
            .texOffs(192, 328).addBox(-9.0F, -4.0F, -13.0F, 18.0F, 4.0F, 26.0F)
            .texOffs(0, 345).addBox(-10.0F, -5.0F, -14.0F, 20.0F, 1.0F, 28.0F)
            .texOffs(438, 404).addBox(8.5F, -4.8F, -13.5F, 2.0F, 5.0F, 27.0F),
            PartPose.offsetAndRotation(51.0F, -30.0F, 0.0F, 0.0F, -0.244346F, 0.0F));

        PartDefinition body = desk.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(356, 0).addBox(-20.0F, -29.0F, -10.0F, 40.0F, 31.0F, 21.0F)
            .texOffs(356, 52).addBox(-24.0F, -33.0F, -11.0F, 48.0F, 17.0F, 23.0F)
            .texOffs(390, 225).addBox(-17.0F, -19.0F, -12.0F, 34.0F, 20.0F, 8.0F)
            .texOffs(474, 303).addBox(-8.0F, -27.0F, -13.0F, 16.0F, 26.0F, 3.0F)
            .texOffs(496, 404).addBox(-3.0F, -24.0F, -14.0F, 6.0F, 7.0F, 2.0F)
            .texOffs(500, 167).addBox(-2.0F, -18.0F, -14.4F, 4.0F, 16.0F, 1.0F)
            .texOffs(210, 272).addBox(-14.0F, -36.0F, -9.0F, 28.0F, 7.0F, 19.0F)
            .texOffs(192, 358).addBox(-11.0F, -37.0F, -7.0F, 22.0F, 3.0F, 15.0F),
            PartPose.offsetAndRotation(0.0F, -20.0F, 12.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition right = body.addOrReplaceChild("right", CubeListBuilder.create()
            .texOffs(306, 121).addBox(-9.0F, -5.0F, -9.0F, 18.0F, 29.0F, 19.0F)
            .texOffs(304, 276).addBox(-10.0F, -3.0F, -10.0F, 20.0F, 9.0F, 21.0F),
            PartPose.offsetAndRotation(-21.0F, -26.0F, 0.6F, 0.0F, 0.0F, 0.366519F));

        PartDefinition rightSleeve = right.addOrReplaceChild("rightSleeve", CubeListBuilder.create()
            .texOffs(204, 159).addBox(-9.0F, -8.0F, -27.0F, 18.0F, 16.0F, 31.0F)
            .texOffs(106, 245).addBox(-10.0F, -9.0F, -31.0F, 20.0F, 18.0F, 9.0F)
            .texOffs(144, 349).addBox(-10.5F, -9.5F, -32.0F, 21.0F, 19.0F, 3.0F)
            .texOffs(474, 225).addBox(-9.0F, -8.0F, -32.5F, 18.0F, 16.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 16.0F, -2.0F, -0.05236F, -0.017453F, -0.366519F));

        PartDefinition left = body.addOrReplaceChild("left", CubeListBuilder.create()
            .texOffs(380, 121).addBox(-9.0F, -5.0F, -9.0F, 18.0F, 29.0F, 19.0F)
            .texOffs(210, 298).addBox(-10.0F, -3.0F, -10.0F, 20.0F, 9.0F, 21.0F),
            PartPose.offsetAndRotation(21.0F, -26.0F, 0.6F, 0.0F, 0.0F, -0.366519F));

        PartDefinition leftSleeve = left.addOrReplaceChild("leftSleeve", CubeListBuilder.create()
            .texOffs(302, 169).addBox(-9.0F, -8.0F, -27.0F, 18.0F, 16.0F, 31.0F)
            .texOffs(454, 121).addBox(-10.0F, -9.0F, -31.0F, 20.0F, 18.0F, 9.0F)
            .texOffs(280, 336).addBox(-10.5F, -9.5F, -32.0F, 21.0F, 19.0F, 3.0F)
            .texOffs(164, 245).addBox(-9.0F, -8.0F, -32.5F, 18.0F, 16.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 16.0F, -2.0F, -0.05236F, 0.017453F, 0.366519F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(468, 349).addBox(-5.0F, -20.0F, -5.0F, 10.0F, 20.0F, 10.0F)
            .texOffs(192, 376).addBox(-6.0F, -11.0F, -6.0F, 12.0F, 3.0F, 12.0F)
            .texOffs(266, 358).addBox(-7.0F, -24.0F, -7.0F, 14.0F, 12.0F, 14.0F)
            .texOffs(144, 371).addBox(-8.0F, -22.0F, -4.0F, 16.0F, 8.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, -34.0F, -4.0F, 0.279253F, 0.0F, 0.0F));

        PartDefinition bend = neck.addOrReplaceChild("bend", CubeListBuilder.create()
            .texOffs(404, 349).addBox(-4.5F, -5.0F, -22.0F, 9.0F, 10.0F, 23.0F)
            .texOffs(306, 105).addBox(-5.5F, -6.0F, -16.0F, 11.0F, 12.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, 0.15708F, 0.0F, 0.0F));

        PartDefinition head = bend.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(304, 236).addBox(-11.0F, -10.0F, -10.0F, 22.0F, 20.0F, 20.0F)
            .texOffs(96, 349).addBox(-10.0F, -8.0F, -12.0F, 20.0F, 21.0F, 4.0F)
            .texOffs(454, 148).addBox(-8.0F, 9.0F, -9.8F, 16.0F, 6.0F, 13.0F)
            .texOffs(500, 184).addBox(-1.5F, -1.0F, -14.0F, 3.0F, 8.0F, 3.0F)
            .texOffs(106, 218).addBox(-12.0F, -12.0F, -11.0F, 24.0F, 5.0F, 22.0F)
            .texOffs(328, 349).addBox(-10.0F, -16.0F, -9.0F, 20.0F, 5.0F, 18.0F)
            .texOffs(496, 413).addBox(-3.0F, -12.5F, -12.2F, 6.0F, 6.0F, 2.0F)
            .texOffs(380, 378).addBox(-1.0F, -11.0F, -12.4F, 2.0F, 3.0F, 1.0F)
            .texOffs(240, 376).addBox(-13.0F, -3.0F, -4.0F, 4.0F, 7.0F, 7.0F)
            .texOffs(498, 0).addBox(-12.5F, -2.0F, -5.0F, 3.0F, 5.0F, 4.0F)
            .texOffs(496, 421).addBox(-8.5F, 3.0F, -13.0F, 7.0F, 1.0F, 1.0F)
            .texOffs(198, 218).addBox(-9.5F, 1.0F, -12.8F, 1.0F, 3.0F, 2.0F)
            .texOffs(438, 382).addBox(9.0F, -3.0F, -4.0F, 4.0F, 7.0F, 7.0F)
            .texOffs(498, 9).addBox(9.5F, -2.0F, -5.0F, 3.0F, 5.0F, 4.0F)
            .texOffs(438, 402).addBox(1.5F, 3.0F, -13.0F, 7.0F, 1.0F, 1.0F)
            .texOffs(488, 116).addBox(8.5F, 1.0F, -12.8F, 1.0F, 3.0F, 2.0F)
            .texOffs(500, 195).addBox(-2.0F, 2.0F, -14.5F, 4.0F, 1.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -23.0F, 0.244346F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 512, 512);
    }
}
