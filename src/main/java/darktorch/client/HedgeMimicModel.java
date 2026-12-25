package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HedgeMimicModel extends EntityModel<LivingEntityRenderState> {
    public HedgeMimicModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
            PartPose.offset(0F, 8F, 0F));
        PartDefinition hedge = body.addOrReplaceChild("hedge", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-16F, -16F, -16F, 32F, 32F, 32F),
            PartPose.offset(0F, 0F, 0F));
        hedge.addOrReplaceChild("blink", CubeListBuilder.create()
            .texOffs(180, 80).addBox(-3F, 0F, 0F, 6F, 2F, 1F),
            PartPose.offset(4F, -4F, -16F));
        hedge.addOrReplaceChild("lid", CubeListBuilder.create()
            .texOffs(196, 80).addBox(-3F, -2F, 0F, 6F, 2F, 1F),
            PartPose.offset(4F, -2F, -14.8F));
        PartDefinition beast = body.addOrReplaceChild("beast", CubeListBuilder.create()
            .texOffs(128, 40).addBox(-7.4F, -4F, -2.5F, 15F, 8F, 14F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition neck = beast.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(128, 0).addBox(-7F, -6F, -6F, 14F, 12F, 12F),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition crown = neck.addOrReplaceChild("crown", CubeListBuilder.create()
            .texOffs(0, 66).addBox(-10F, -7F, -18F, 20F, 5F, 20F)
            .texOffs(90, 66).addBox(-9.48F, -2.2F, -17.8F, 2F, 6F, 2F)
            .texOffs(90, 76).addBox(-5.24F, -2.2F, -17.8F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(-1F, -2.2F, -17.8F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(3.24F, -2.2F, -17.8F, 2F, 4F, 2F)
            .texOffs(90, 66).addBox(7.48F, -2.2F, -17.8F, 2F, 6F, 2F)
            .texOffs(90, 76).addBox(-9.5F, -2.3F, -14F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(-9.5F, -2.3F, -9.7F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(-9.5F, -2.3F, -5.4F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(7.5F, -2.3F, -14F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(7.5F, -2.3F, -9.7F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(7.5F, -2.3F, -5.4F, 2F, 4F, 2F),
            PartPose.offset(0F, 0F, 0F));
        neck.addOrReplaceChild("trap", CubeListBuilder.create()
            .texOffs(0, 94).addBox(-10F, 2F, -18F, 20F, 5F, 20F)
            .texOffs(90, 66).addBox(-7.36F, -3.8F, -17.8F, 2F, 6F, 2F)
            .texOffs(90, 76).addBox(-3.12F, -1.8F, -17.8F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(1.12F, -1.8F, -17.8F, 2F, 4F, 2F)
            .texOffs(90, 66).addBox(5.36F, -3.8F, -17.8F, 2F, 6F, 2F)
            .texOffs(90, 76).addBox(-9.5F, -1.7F, -11.85F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(-9.5F, -1.7F, -7.55F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(-9.5F, -1.7F, -3.25F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(7.5F, -1.7F, -11.85F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(7.5F, -1.7F, -7.55F, 2F, 4F, 2F)
            .texOffs(90, 76).addBox(7.5F, -1.7F, -3.25F, 2F, 4F, 2F),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition rightBriar = crown.addOrReplaceChild("rightBriar", CubeListBuilder.create()
            .texOffs(106, 66).addBox(-1.5F, -10F, -1.5F, 3F, 11F, 3F)
            .texOffs(120, 66).addBox(-1F, -15F, -1F, 2F, 5F, 2F),
            PartPose.offsetAndRotation(-7F, -6F, -8F, 0.6283F, 0F, -0.4887F));
        rightBriar.addOrReplaceChild("rightFork", CubeListBuilder.create()
            .texOffs(120, 66).addBox(-1F, -5F, -1F, 2F, 5F, 2F),
            PartPose.offsetAndRotation(0F, -6F, 0F, -1.0123F, 0F, -0.2967F));
        crown.addOrReplaceChild("rightBud", CubeListBuilder.create()
            .texOffs(140, 66).addBox(-2.5F, -3F, -2.5F, 5F, 4F, 5F),
            PartPose.offsetAndRotation(-6F, -7F, -14F, 0F, 0F, -0.2094F));
        PartDefinition rightFore = beast.addOrReplaceChild("rightFore", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-11F, -2F, -2F, 11F, 4F, 4F)
            .texOffs(40, 124).addBox(-12.5F, -5F, -1.62F, 3F, 6F, 3F),
            PartPose.offsetAndRotation(-6F, 0F, -1.7F, 0F, -0.5061F, 0.3491F));
        rightFore.addOrReplaceChild("rightForeRoot", CubeListBuilder.create()
            .texOffs(56, 124).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
            .texOffs(70, 124).addBox(-1F, 13F, -1F, 2F, 7F, 2F),
            PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, -0.2443F));
        PartDefinition rightMiddle = beast.addOrReplaceChild("rightMiddle", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-16F, -2F, -2F, 16F, 4F, 4F)
            .texOffs(40, 124).addBox(-17.5F, -5F, -1.62F, 3F, 6F, 3F),
            PartPose.offsetAndRotation(-6F, 0F, 3.8F, 0F, 0F, 0.3491F));
        rightMiddle.addOrReplaceChild("rightMiddleRoot", CubeListBuilder.create()
            .texOffs(56, 124).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
            .texOffs(70, 124).addBox(-1F, 13F, -1F, 2F, 7F, 2F),
            PartPose.offsetAndRotation(-16F, 0F, 0F, 0F, 0F, -0.384F));
        PartDefinition rightRear = beast.addOrReplaceChild("rightRear", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-11F, -2F, -2F, 11F, 4F, 4F)
            .texOffs(40, 124).addBox(-12.5F, -5F, -1.62F, 3F, 6F, 3F),
            PartPose.offsetAndRotation(-6F, 0F, 9.3F, 0F, 0.5061F, 0.3491F));
        rightRear.addOrReplaceChild("rightRearRoot", CubeListBuilder.create()
            .texOffs(56, 124).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
            .texOffs(70, 124).addBox(-1F, 13F, -1F, 2F, 7F, 2F),
            PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, -0.2443F));
        PartDefinition leftBriar = crown.addOrReplaceChild("leftBriar", CubeListBuilder.create()
            .texOffs(106, 66).addBox(-1.5F, -10F, -1.5F, 3F, 11F, 3F)
            .texOffs(120, 66).addBox(-1F, -15F, -1F, 2F, 5F, 2F),
            PartPose.offsetAndRotation(7F, -6F, -8F, 0.6283F, 0F, 0.4887F));
        leftBriar.addOrReplaceChild("leftFork", CubeListBuilder.create()
            .texOffs(120, 66).addBox(-1F, -5F, -1F, 2F, 5F, 2F),
            PartPose.offsetAndRotation(0F, -6F, 0F, -1.0123F, 0F, 0.2967F));
        crown.addOrReplaceChild("leftBud", CubeListBuilder.create()
            .texOffs(140, 66).addBox(-2.5F, -3F, -2.5F, 5F, 4F, 5F),
            PartPose.offsetAndRotation(6F, -7F, -14F, 0F, 0F, 0.2094F));
        PartDefinition leftFore = beast.addOrReplaceChild("leftFore", CubeListBuilder.create()
            .texOffs(0, 124).addBox(0F, -2F, -2F, 11F, 4F, 4F)
            .texOffs(40, 124).addBox(9.5F, -5F, -1.62F, 3F, 6F, 3F),
            PartPose.offsetAndRotation(6F, 0F, -1.7F, 0F, 0.5061F, -0.3491F));
        leftFore.addOrReplaceChild("leftForeRoot", CubeListBuilder.create()
            .texOffs(56, 124).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
            .texOffs(70, 124).addBox(-1F, 13F, -1F, 2F, 7F, 2F),
            PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 0.2443F));
        PartDefinition leftMiddle = beast.addOrReplaceChild("leftMiddle", CubeListBuilder.create()
            .texOffs(0, 124).addBox(0F, -2F, -2F, 16F, 4F, 4F)
            .texOffs(40, 124).addBox(14.5F, -5F, -1.62F, 3F, 6F, 3F),
            PartPose.offsetAndRotation(6F, 0F, 3.8F, 0F, 0F, -0.3491F));
        leftMiddle.addOrReplaceChild("leftMiddleRoot", CubeListBuilder.create()
            .texOffs(56, 124).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
            .texOffs(70, 124).addBox(-1F, 13F, -1F, 2F, 7F, 2F),
            PartPose.offsetAndRotation(16F, 0F, 0F, 0F, 0F, 0.384F));
        PartDefinition leftRear = beast.addOrReplaceChild("leftRear", CubeListBuilder.create()
            .texOffs(0, 124).addBox(0F, -2F, -2F, 11F, 4F, 4F)
            .texOffs(40, 124).addBox(9.5F, -5F, -1.62F, 3F, 6F, 3F),
            PartPose.offsetAndRotation(6F, 0F, 9.3F, 0F, -0.5061F, -0.3491F));
        leftRear.addOrReplaceChild("leftRearRoot", CubeListBuilder.create()
            .texOffs(56, 124).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
            .texOffs(70, 124).addBox(-1F, 13F, -1F, 2F, 7F, 2F),
            PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 0.2443F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
