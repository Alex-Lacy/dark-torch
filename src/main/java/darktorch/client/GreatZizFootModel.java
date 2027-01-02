package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreatZizFootModel extends EntityModel<LivingEntityRenderState> {
    public GreatZizFootModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition foot = root.addOrReplaceChild("foot",
                CubeListBuilder.create(),
                PartPose.offset(0F, 16F, 0F));
        foot.addOrReplaceChild("shin",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-11F, -48F, -11F, 22F, 48F, 22F),
                PartPose.offset(0F, -8F, 0F));
        foot.addOrReplaceChild("ankle",
                CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-12F, -12F, -12F, 24F, 17F, 24F)
                        .texOffs(88, 41).addBox(-14F, -6F, -14F, 28F, 14F, 25F)
                        .texOffs(194, 70).addBox(-9F, -15F, -13F, 18F, 9F, 7F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition inner = foot.addOrReplaceChild("inner",
                CubeListBuilder.create()
                        .texOffs(72, 80).addBox(-5F, -4F, -21F, 10F, 11F, 23F)
                        .texOffs(194, 29).addBox(-5.5F, -5F, -20F, 11F, 13F, 10F)
                        .texOffs(180, 86).addBox(-4F, -6F, -19F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(8F, 0F, -7F, 0F, -0.6108652F, 0F));
        inner.addOrReplaceChild("inner_claw",
                CubeListBuilder.create()
                        .texOffs(194, 52).addBox(-4F, -3.7F, -6F, 8F, 10F, 8F)
                        .texOffs(138, 80).addBox(-3F, -2F, -10F, 6F, 10F, 6F)
                        .texOffs(162, 80).addBox(-2F, 3F, -12F, 4F, 8F, 5F)
                        .texOffs(244, 29).addBox(-1F, 10F, -11F, 2F, 3F, 3F),
                PartPose.offset(0F, 0F, -21F));
        PartDefinition middle = foot.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(0, 70).addBox(-5F, -3.87F, -24F, 10F, 11F, 26F)
                        .texOffs(194, 29).addBox(-5.5F, -5F, -23F, 11F, 13F, 10F)
                        .texOffs(180, 86).addBox(-4F, -6F, -22F, 8F, 3F, 6F),
                PartPose.offset(0F, 0F, -9F));
        middle.addOrReplaceChild("middle_claw",
                CubeListBuilder.create()
                        .texOffs(194, 52).addBox(-4F, -3.7F, -6F, 8F, 10F, 8F)
                        .texOffs(138, 80).addBox(-3F, -2F, -10F, 6F, 10F, 6F)
                        .texOffs(162, 80).addBox(-2F, 3F, -12F, 4F, 8F, 5F)
                        .texOffs(244, 29).addBox(-1F, 10F, -11F, 2F, 3F, 3F),
                PartPose.offset(0F, 0F, -24F));
        PartDefinition outer = foot.addOrReplaceChild("outer",
                CubeListBuilder.create()
                        .texOffs(72, 80).addBox(-5F, -3.74F, -21F, 10F, 11F, 23F)
                        .texOffs(194, 29).addBox(-5.5F, -5F, -20F, 11F, 13F, 10F)
                        .texOffs(180, 86).addBox(-4F, -6F, -19F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(-8F, 0F, -7F, 0F, 0.6108652F, 0F));
        outer.addOrReplaceChild("outer_claw",
                CubeListBuilder.create()
                        .texOffs(194, 52).addBox(-4F, -3.7F, -6F, 8F, 10F, 8F)
                        .texOffs(138, 80).addBox(-3F, -2F, -10F, 6F, 10F, 6F)
                        .texOffs(162, 80).addBox(-2F, 3F, -12F, 4F, 8F, 5F)
                        .texOffs(244, 29).addBox(-1F, 10F, -11F, 2F, 3F, 3F),
                PartPose.offset(0F, 0F, -21F));
        PartDefinition hind = foot.addOrReplaceChild("hind",
                CubeListBuilder.create()
                        .texOffs(194, 0).addBox(-5F, -3.61F, -16F, 10F, 11F, 18F)
                        .texOffs(194, 29).addBox(-5.5F, -5F, -15F, 11F, 13F, 10F)
                        .texOffs(180, 86).addBox(-4F, -6F, -14F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(1F, 0F, 7F, 0F, 3.001966F, 0F));
        hind.addOrReplaceChild("hind_claw",
                CubeListBuilder.create()
                        .texOffs(194, 52).addBox(-4F, -3.7F, -6F, 8F, 10F, 8F)
                        .texOffs(138, 80).addBox(-3F, -2F, -10F, 6F, 10F, 6F)
                        .texOffs(162, 80).addBox(-2F, 3F, -12F, 4F, 8F, 5F)
                        .texOffs(244, 29).addBox(-1F, 10F, -11F, 2F, 3F, 3F),
                PartPose.offset(0F, 0F, -16F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
