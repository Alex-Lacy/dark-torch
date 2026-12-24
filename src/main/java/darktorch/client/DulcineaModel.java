package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DulcineaModel extends EntityModel<LivingEntityRenderState> {
    public DulcineaModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition girl = root.addOrReplaceChild("girl", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0.0F, -3.0F, 9.0F, 6.0F, 6.0F)
                .texOffs(30, 0).addBox(-5.5F, 5.0F, -4.0F, 11.0F, 6.0F, 8.0F)
                .texOffs(68, 0).addBox(-3.5F, 0.0F, -4.3F, 7.0F, 10.0F, 1.0F)
                .texOffs(84, 0).addBox(-5.0F, -0.8F, -3.7F, 10.0F, 2.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition shoeL = girl.addOrReplaceChild("shoeL", CubeListBuilder.create()
                .texOffs(118, 0).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 3.0F, 6.0F)
                .texOffs(138, 0).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(3.0F, 10.0F, -1.0F, 0.0F, -0.27925F, 0.0F));
        PartDefinition shoeR = girl.addOrReplaceChild("shoeR", CubeListBuilder.create()
                .texOffs(152, 0).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 3.0F, 6.0F)
                .texOffs(172, 0).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, 10.0F, 1.0F, 0.0F, 0.27925F, 0.0F));
        PartDefinition waist = girl.addOrReplaceChild("waist", CubeListBuilder.create()
                .texOffs(186, 0).addBox(-4.0F, -8.0F, -2.5F, 8.0F, 8.0F, 5.0F)
                .texOffs(212, 0).addBox(-3.5F, -10.0F, -2.0F, 7.0F, 3.0F, 4.0F)
                .texOffs(234, 0).addBox(-2.0F, -11.0F, -1.5F, 4.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.12217F, -0.12217F, 0.08727F));
        PartDefinition face = waist.addOrReplaceChild("face", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 7.0F, 7.0F)
                .texOffs(30, 14).addBox(-3.5F, -8.0F, -3.8F, 7.0F, 2.0F, 8.0F)
                .texOffs(60, 14).addBox(-4.5F, -7.4F, -2.0F, 9.0F, 3.0F, 6.0F)
                .texOffs(90, 14).addBox(-3.5F, -5.0F, 2.3F, 7.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.15708F, 0.12217F, -0.17453F));
        PartDefinition knot = face.addOrReplaceChild("knot", CubeListBuilder.create()
                .texOffs(108, 14).addBox(-1.0F, -1.0F, 0.0F, 3.0F, 2.0F, 2.0F)
                .texOffs(118, 14).addBox(-0.5F, 0.0F, 0.6F, 2.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, -4.0F, 4.0F, 0.20944F, 0.0F, -0.31416F));
        PartDefinition plait = face.addOrReplaceChild("plait", CubeListBuilder.create()
                .texOffs(124, 14).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 6.0F, 3.0F)
                .texOffs(136, 14).addBox(-1.0F, 6.0F, -0.5F, 2.0F, 2.0F, 2.0F)
                .texOffs(144, 14).addBox(-1.0F, 8.0F, -0.6F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, -2.0F, 4.0F, 0.40143F, 0.0F, -0.12217F));
        PartDefinition shoulders = waist.addOrReplaceChild("shoulders", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition elbows = shoulders.addOrReplaceChild("elbows", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.31416F, 0.0F, 0.0F));
        PartDefinition sleeveL = shoulders.addOrReplaceChild("sleeveL", CubeListBuilder.create()
                .texOffs(152, 14).addBox(-2.0F, -1.5F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(168, 14).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(188, 14).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition handL = elbows.addOrReplaceChild("handL", CubeListBuilder.create()
                .texOffs(200, 14).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F)
                .texOffs(222, 14).addBox(-1.0F, -1.0F, -9.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(232, 14).addBox(-2.1F, -1.65F, -9.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(6.15F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition sleeveR = shoulders.addOrReplaceChild("sleeveR", CubeListBuilder.create()
                .texOffs(238, 14).addBox(-2.0F, -1.5F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(0, 28).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(20, 28).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition handR = elbows.addOrReplaceChild("handR", CubeListBuilder.create()
                .texOffs(32, 28).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F)
                .texOffs(54, 28).addBox(-1.0F, -1.0F, -9.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(64, 28).addBox(1.1F, -1.65F, -9.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-6.15F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition sieve = elbows.addOrReplaceChild("sieve", CubeListBuilder.create()
                .texOffs(70, 28).addBox(-4.0F, 0.45F, -4.0F, 8.0F, 1.0F, 8.0F)
                .texOffs(102, 28).addBox(-5.0F, -1.0F, -5.0F, 10.0F, 3.0F, 1.0F)
                .texOffs(124, 28).addBox(-5.0F, -1.0F, 4.0F, 10.0F, 3.0F, 1.0F)
                .texOffs(146, 28).addBox(-5.0F, -0.95F, -4.0F, 1.0F, 3.0F, 8.0F)
                .texOffs(164, 28).addBox(4.0F, -0.95F, -4.0F, 1.0F, 3.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition grain0 = sieve.addOrReplaceChild("grain0", CubeListBuilder.create()
                .texOffs(182, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition grain1 = sieve.addOrReplaceChild("grain1", CubeListBuilder.create()
                .texOffs(186, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 0.0F, 1.0F, 0.0F, 0.59341F, 0.0F));
        PartDefinition grain2 = sieve.addOrReplaceChild("grain2", CubeListBuilder.create()
                .texOffs(190, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 1.18682F, 0.0F));
        PartDefinition grain3 = sieve.addOrReplaceChild("grain3", CubeListBuilder.create()
                .texOffs(194, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 2.0F, 0.0F, 1.78024F, 0.0F));
        PartDefinition grain4 = sieve.addOrReplaceChild("grain4", CubeListBuilder.create()
                .texOffs(198, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 2.37365F, 0.0F));
        PartDefinition grain5 = sieve.addOrReplaceChild("grain5", CubeListBuilder.create()
                .texOffs(202, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 0.0F, -2.0F, 0.0F, 2.96706F, 0.0F));
        PartDefinition grain6 = sieve.addOrReplaceChild("grain6", CubeListBuilder.create()
                .texOffs(206, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 0.0F, 1.0F, 0.0F, 3.56047F, 0.0F));
        PartDefinition lady = root.addOrReplaceChild("lady", CubeListBuilder.create()
                .texOffs(210, 28).addBox(-5.0F, 0.0F, -3.5F, 10.0F, 9.0F, 7.0F)
                .texOffs(0, 44).addBox(-6.0F, 8.0F, -4.5F, 12.0F, 8.0F, 9.0F)
                .texOffs(42, 44).addBox(-7.0F, 15.0F, -5.1F, 14.0F, 3.0F, 10.0F)
                .texOffs(90, 44).addBox(-3.0F, -0.75F, -5.2F, 6.0F, 17.0F, 1.0F),
                PartPose.offsetAndRotation(0.08F, 4.88F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition bodice = lady.addOrReplaceChild("bodice", CubeListBuilder.create()
                .texOffs(104, 44).addBox(-4.5F, -12.0F, -3.0F, 9.0F, 13.0F, 6.0F)
                .texOffs(134, 44).addBox(-5.0F, -2.0F, -3.5F, 10.0F, 2.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.12217F, -0.12217F, 0.08727F));
        PartDefinition veil = bodice.addOrReplaceChild("veil", CubeListBuilder.create()
                .texOffs(168, 44).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                .texOffs(200, 44).addBox(-4.5F, -8.5F, -2.0F, 9.0F, 2.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.15708F, 0.12217F, -0.17453F));
        PartDefinition mantle = veil.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(232, 44).addBox(-5.0F, 0.0F, -0.5F, 10.0F, 22.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.7F, 4.0F, 0.20944F, 0.0F, 0.0F));
        PartDefinition halo = veil.addOrReplaceChild("halo", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -3.0F, 11.0F, 0.29671F, 0.0F, 0.0F));
        PartDefinition ray0 = halo.addOrReplaceChild("ray0", CubeListBuilder.create()
                .texOffs(0, 68).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition ray1 = halo.addOrReplaceChild("ray1", CubeListBuilder.create()
                .texOffs(4, 68).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3927F));
        PartDefinition ray2 = halo.addOrReplaceChild("ray2", CubeListBuilder.create()
                .texOffs(8, 68).addBox(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition ray3 = halo.addOrReplaceChild("ray3", CubeListBuilder.create()
                .texOffs(12, 68).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.1781F));
        PartDefinition ray4 = halo.addOrReplaceChild("ray4", CubeListBuilder.create()
                .texOffs(16, 68).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
        PartDefinition ray5 = halo.addOrReplaceChild("ray5", CubeListBuilder.create()
                .texOffs(20, 68).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9635F));
        PartDefinition ray6 = halo.addOrReplaceChild("ray6", CubeListBuilder.create()
                .texOffs(24, 68).addBox(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.35619F));
        PartDefinition ray7 = halo.addOrReplaceChild("ray7", CubeListBuilder.create()
                .texOffs(28, 68).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.74889F));
        PartDefinition ray8 = halo.addOrReplaceChild("ray8", CubeListBuilder.create()
                .texOffs(32, 68).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.14159F));
        PartDefinition ray9 = halo.addOrReplaceChild("ray9", CubeListBuilder.create()
                .texOffs(36, 68).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.53429F));
        PartDefinition ray10 = halo.addOrReplaceChild("ray10", CubeListBuilder.create()
                .texOffs(40, 68).addBox(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.92699F));
        PartDefinition ray11 = halo.addOrReplaceChild("ray11", CubeListBuilder.create()
                .texOffs(44, 68).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.31969F));
        PartDefinition ray12 = halo.addOrReplaceChild("ray12", CubeListBuilder.create()
                .texOffs(48, 68).addBox(-0.5F, -13.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.71239F));
        PartDefinition ray13 = halo.addOrReplaceChild("ray13", CubeListBuilder.create()
                .texOffs(52, 68).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.10509F));
        PartDefinition ray14 = halo.addOrReplaceChild("ray14", CubeListBuilder.create()
                .texOffs(56, 68).addBox(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.49779F));
        PartDefinition ray15 = halo.addOrReplaceChild("ray15", CubeListBuilder.create()
                .texOffs(60, 68).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.89049F));
        PartDefinition armL = bodice.addOrReplaceChild("armL", CubeListBuilder.create()
                .texOffs(64, 68).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 9.0F, 4.0F)
                .texOffs(78, 68).addBox(-2.0F, 5.1F, -2.5F, 4.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, -0.5236F, 0.0F, -0.12217F));
        PartDefinition palmL = armL.addOrReplaceChild("palmL", CubeListBuilder.create()
                .texOffs(96, 68).addBox(-1.0F, -1.5F, -9.0F, 2.0F, 3.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.31416F, 0.24435F, 0.0F));
        PartDefinition silkL = armL.addOrReplaceChild("silkL", CubeListBuilder.create()
                .texOffs(120, 68).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 16.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 1.0F, 0.73304F, 0.0F, 0.0F));
        PartDefinition armR = bodice.addOrReplaceChild("armR", CubeListBuilder.create()
                .texOffs(126, 68).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 9.0F, 4.0F)
                .texOffs(140, 68).addBox(-2.0F, 5.1F, -2.5F, 4.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, -0.5236F, 0.0F, 0.12217F));
        PartDefinition palmR = armR.addOrReplaceChild("palmR", CubeListBuilder.create()
                .texOffs(158, 68).addBox(-1.0F, -1.5F, -9.0F, 2.0F, 3.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.31416F, -0.24435F, 0.0F));
        PartDefinition silkR = armR.addOrReplaceChild("silkR", CubeListBuilder.create()
                .texOffs(182, 68).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 16.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 1.0F, 0.73304F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
