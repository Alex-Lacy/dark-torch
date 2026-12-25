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
                .texOffs(0, 42).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 14.0F, 6.0F)
                .texOffs(28, 42).addBox(-4.5F, -0.7F, -3.5F, 9.0F, 2.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition stepL = lady.addOrReplaceChild("stepL", CubeListBuilder.create()
                .texOffs(60, 42).addBox(-1.5F, -4.0F, -3.0F, 3.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(2.9F, 17.0F, -1.45F, 0.0F, -0.27925F, 0.0F));
        PartDefinition pleatL = lady.addOrReplaceChild("pleatL", CubeListBuilder.create()
                .texOffs(78, 42).addBox(-1.5F, 0.0F, -3.5F, 3.0F, 14.0F, 7.0F),
                PartPose.offsetAndRotation(3.0F, 0.5F, 0.0F, -0.06981F, 0.0F, -0.15708F));
        PartDefinition stepR = lady.addOrReplaceChild("stepR", CubeListBuilder.create()
                .texOffs(98, 42).addBox(-1.5F, -4.0F, -3.0F, 3.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(-2.9F, 17.0F, 1.45F, 0.0F, 0.27925F, 0.0F));
        PartDefinition pleatR = lady.addOrReplaceChild("pleatR", CubeListBuilder.create()
                .texOffs(116, 42).addBox(-1.5F, 0.0F, -3.5F, 3.0F, 14.0F, 7.0F),
                PartPose.offsetAndRotation(-3.0F, 0.5F, 0.0F, 0.06981F, 0.0F, 0.15708F));
        PartDefinition bib = lady.addOrReplaceChild("bib", CubeListBuilder.create()
                .texOffs(136, 42).addBox(-3.0F, 0.0F, -0.55F, 6.0F, 13.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.25F, -3.6F, -0.08727F, 0.0F, 0.05236F));
        PartDefinition bodice = lady.addOrReplaceChild("bodice", CubeListBuilder.create()
                .texOffs(150, 42).addBox(-3.5F, -10.0F, -2.5F, 7.0F, 11.0F, 5.0F)
                .texOffs(174, 42).addBox(-2.0F, -12.0F, -1.5F, 4.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.15708F, -0.22689F, 0.17453F));
        PartDefinition brow = bodice.addOrReplaceChild("brow", CubeListBuilder.create()
                .texOffs(188, 42).addBox(-3.5F, -7.0F, -3.7F, 7.0F, 7.0F, 7.0F)
                .texOffs(216, 42).addBox(-4.0F, -7.6F, -3.2F, 8.0F, 2.0F, 7.0F)
                .texOffs(0, 63).addBox(-4.5F, -6.5F, -1.8F, 9.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 0.15708F, 0.27925F, -0.38397F));
        PartDefinition tie = brow.addOrReplaceChild("tie", CubeListBuilder.create()
                .texOffs(30, 63).addBox(-1.5F, -1.0F, -0.4F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, -4.0F, 4.0F, 0.20944F, 0.0F, 0.2618F));
        PartDefinition ribbon = tie.addOrReplaceChild("ribbon", CubeListBuilder.create()
                .texOffs(40, 63).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.2618F, -0.27925F, 0.75049F));
        PartDefinition fringe = ribbon.addOrReplaceChild("fringe", CubeListBuilder.create()
                .texOffs(48, 63).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.7F, 0.0F, -0.10472F, 0.0F, -0.55851F));
        PartDefinition end = tie.addOrReplaceChild("end", CubeListBuilder.create()
                .texOffs(54, 63).addBox(-1.0F, 0.0F, -0.6F, 2.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.40143F, 0.0F, 0.27925F));
        PartDefinition braid = brow.addOrReplaceChild("braid", CubeListBuilder.create()
                .texOffs(60, 63).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, -2.0F, 4.0F, 0.41888F, 0.0F, -0.17453F));
        PartDefinition reach = bodice.addOrReplaceChild("reach", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -8.5F, 0.0F, -0.55851F, 0.0F, 0.0F));
        PartDefinition lift = reach.addOrReplaceChild("lift", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.2618F, 0.0F, 0.0F));
        PartDefinition puffL = reach.addOrReplaceChild("puffL", CubeListBuilder.create()
                .texOffs(68, 63).addBox(-2.0F, -1.7F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(84, 63).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(104, 63).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(5.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.12217F));
        PartDefinition gripL = lift.addOrReplaceChild("gripL", CubeListBuilder.create()
                .texOffs(116, 63).addBox(-1.0F, -1.0F, -9.0F, 2.0F, 2.0F, 10.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition puffR = reach.addOrReplaceChild("puffR", CubeListBuilder.create()
                .texOffs(140, 63).addBox(-2.0F, -1.7F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(156, 63).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(176, 63).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-5.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.12217F));
        PartDefinition gripR = lift.addOrReplaceChild("gripR", CubeListBuilder.create()
                .texOffs(188, 63).addBox(-1.0F, -1.0F, -9.0F, 2.0F, 2.0F, 10.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition basket = lift.addOrReplaceChild("basket", CubeListBuilder.create()
                .texOffs(212, 63).addBox(-4.0F, 0.45F, -4.0F, 8.0F, 1.0F, 8.0F)
                .texOffs(0, 76).addBox(-5.0F, -1.0F, -5.0F, 10.0F, 3.0F, 1.0F)
                .texOffs(22, 76).addBox(-5.0F, -1.0F, 4.0F, 10.0F, 3.0F, 1.0F)
                .texOffs(44, 76).addBox(-5.0F, -0.95F, -4.0F, 1.0F, 3.0F, 8.0F)
                .texOffs(62, 76).addBox(4.0F, -0.95F, -4.0F, 1.0F, 3.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition seed0 = basket.addOrReplaceChild("seed0", CubeListBuilder.create()
                .texOffs(80, 76).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, -0.2F, -2.0F, 0.0F, 0.0F, 0.2618F));
        PartDefinition seed1 = basket.addOrReplaceChild("seed1", CubeListBuilder.create()
                .texOffs(84, 76).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, -0.2F, 2.0F, 0.0F, 0.54105F, 0.2618F));
        PartDefinition seed2 = basket.addOrReplaceChild("seed2", CubeListBuilder.create()
                .texOffs(88, 76).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.2F, -2.0F, 0.0F, 1.0821F, 0.2618F));
        PartDefinition seed3 = basket.addOrReplaceChild("seed3", CubeListBuilder.create()
                .texOffs(92, 76).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -0.2F, 1.0F, 0.0F, 1.62316F, 0.2618F));
        PartDefinition seed4 = basket.addOrReplaceChild("seed4", CubeListBuilder.create()
                .texOffs(96, 76).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -0.2F, -2.0F, 0.0F, 2.16421F, 0.2618F));
        PartDefinition seed5 = basket.addOrReplaceChild("seed5", CubeListBuilder.create()
                .texOffs(100, 76).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, -0.2F, 0.0F, 0.0F, 2.70526F, 0.2618F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
