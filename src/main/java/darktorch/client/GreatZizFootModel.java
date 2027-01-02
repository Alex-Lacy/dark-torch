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
        PartDefinition shin = foot.addOrReplaceChild("shin",
                CubeListBuilder.create()
                        .texOffs(62, 0).addBox(-5F, -48F, -10F, 10F, 48F, 21F)
                        .texOffs(124, 0).addBox(-11F, -48F, -5F, 22F, 48F, 10F)
                        .texOffs(166, 208).addBox(-11F, -48F, -11F, 22F, 1F, 22F)
                        .texOffs(42, 224).addBox(-7F, -47.6F, -11F, 14F, 7F, 4F)
                        .texOffs(42, 224).addBox(-7F, -39.6F, -11F, 14F, 7F, 4F)
                        .texOffs(42, 224).addBox(-7F, -31.6F, -11F, 14F, 7F, 4F)
                        .texOffs(42, 224).addBox(-7F, -23.6F, -11F, 14F, 7F, 4F)
                        .texOffs(42, 224).addBox(-7F, -15.6F, -11F, 14F, 7F, 4F)
                        .texOffs(42, 224).addBox(-7F, -7.6F, -11F, 14F, 7F, 4F),
                PartPose.offset(0F, -8F, 0F));
        shin.addOrReplaceChild("facets",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -48F, -11F, 9F, 48F, 22F)
                        .texOffs(188, 0).addBox(-11F, -48F, -4.5F, 22F, 48F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        PartDefinition ankle = foot.addOrReplaceChild("ankle",
                CubeListBuilder.create()
                        .texOffs(92, 104).addBox(-11.5F, -17.3F, -10.4F, 23F, 20F, 20F)
                        .texOffs(100, 144).addBox(-15F, -13F, -9F, 30F, 16F, 18F)
                        .texOffs(0, 70).addBox(-10F, -13.3F, -13F, 20F, 17F, 26F)
                        .texOffs(0, 144).addBox(-13F, -7.25F, -12F, 26F, 15F, 24F)
                        .texOffs(88, 212).addBox(-9F, -14F, -14F, 18F, 9F, 5F),
                PartPose.offset(0F, 0F, 0F));
        ankle.addOrReplaceChild("knuckle",
                CubeListBuilder.create()
                        .texOffs(124, 58).addBox(-7F, -12.7F, -15F, 14F, 16F, 30F)
                        .texOffs(166, 178).addBox(-15F, -12.5F, -7F, 30F, 16F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        PartDefinition inner = foot.addOrReplaceChild("inner",
                CubeListBuilder.create()
                        .texOffs(100, 178).addBox(-5F, -4F, -21F, 10F, 11F, 23F)
                        .texOffs(56, 183).addBox(-5.5F, -5F, -20F, 11F, 13F, 10F)
                        .texOffs(134, 212).addBox(-4F, -6F, -19F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(8F, 0F, -7F, 0F, -0.6108652F, 0F));
        inner.addOrReplaceChild("inner_claw",
                CubeListBuilder.create()
                        .texOffs(56, 206).addBox(-4F, -3.7F, -6F, 8F, 10F, 8F)
                        .texOffs(0, 212).addBox(-3F, -2F, -10F, 6F, 10F, 6F)
                        .texOffs(24, 212).addBox(-2F, 3F, -12F, 4F, 8F, 5F)
                        .texOffs(134, 221).addBox(-1F, 10F, -11F, 2F, 3F, 3F),
                PartPose.offset(0F, 0F, -21F));
        PartDefinition middle = foot.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(178, 104).addBox(-5F, -3.87F, -24F, 10F, 11F, 26F)
                        .texOffs(56, 183).addBox(-5.5F, -5F, -23F, 11F, 13F, 10F)
                        .texOffs(134, 212).addBox(-4F, -6F, -22F, 8F, 3F, 6F),
                PartPose.offset(0F, 0F, -9F));
        middle.addOrReplaceChild("middle_claw",
                CubeListBuilder.create()
                        .texOffs(56, 206).addBox(-4F, -3.7F, -6F, 8F, 10F, 8F)
                        .texOffs(0, 212).addBox(-3F, -2F, -10F, 6F, 10F, 6F)
                        .texOffs(24, 212).addBox(-2F, 3F, -12F, 4F, 8F, 5F)
                        .texOffs(134, 221).addBox(-1F, 10F, -11F, 2F, 3F, 3F),
                PartPose.offset(0F, 0F, -24F));
        PartDefinition outer = foot.addOrReplaceChild("outer",
                CubeListBuilder.create()
                        .texOffs(100, 178).addBox(-5F, -3.74F, -21F, 10F, 11F, 23F)
                        .texOffs(56, 183).addBox(-5.5F, -5F, -20F, 11F, 13F, 10F)
                        .texOffs(134, 212).addBox(-4F, -6F, -19F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(-8F, 0F, -7F, 0F, 0.6108652F, 0F));
        outer.addOrReplaceChild("outer_claw",
                CubeListBuilder.create()
                        .texOffs(56, 206).addBox(-4F, -3.7F, -6F, 8F, 10F, 8F)
                        .texOffs(0, 212).addBox(-3F, -2F, -10F, 6F, 10F, 6F)
                        .texOffs(24, 212).addBox(-2F, 3F, -12F, 4F, 8F, 5F)
                        .texOffs(134, 221).addBox(-1F, 10F, -11F, 2F, 3F, 3F),
                PartPose.offset(0F, 0F, -21F));
        PartDefinition hind = foot.addOrReplaceChild("hind",
                CubeListBuilder.create()
                        .texOffs(0, 183).addBox(-5F, -3.61F, -16F, 10F, 11F, 18F)
                        .texOffs(56, 183).addBox(-5.5F, -5F, -15F, 11F, 13F, 10F)
                        .texOffs(134, 212).addBox(-4F, -6F, -14F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(1F, 0F, 7F, 0F, 3.001966F, 0F));
        hind.addOrReplaceChild("hind_claw",
                CubeListBuilder.create()
                        .texOffs(56, 206).addBox(-4F, -3.7F, -6F, 8F, 10F, 8F)
                        .texOffs(0, 212).addBox(-3F, -2F, -10F, 6F, 10F, 6F)
                        .texOffs(24, 212).addBox(-2F, 3F, -12F, 4F, 8F, 5F)
                        .texOffs(134, 221).addBox(-1F, 10F, -11F, 2F, 3F, 3F),
                PartPose.offset(0F, 0F, -16F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
