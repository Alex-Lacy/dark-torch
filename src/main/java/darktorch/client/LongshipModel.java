package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.BoatRenderState;

public class LongshipModel extends EntityModel<BoatRenderState> {
    public LongshipModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition hull = mesh.getRoot().addOrReplaceChild("hull", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.5F, 21F, -13F, 23F, 3F, 28F), PartPose.ZERO);

        for (int s = -1; s <= 1; s += 2) {
            PartDefinition side = hull.addOrReplaceChild("side" + s, CubeListBuilder.create()
                    .texOffs(0, 32).addBox(-1F, 12F, -14F, 2F, 11F, 28F)
                    .texOffs(64, 32).addBox(-1.5F, 10.6F, -14F, 3F, 2F, 28F),
                    PartPose.offset(s * 11.5F, 0F, 1F));
            side.addOrReplaceChild("oarlock", CubeListBuilder.create()
                    .texOffs(142, 32).addBox(-2F, 9.95F, 2.5F, 4F, 3F, 2F), PartPose.ZERO);
            // Paired leaves form a raised accordion fold between successive pins.
            for (int bay = 0; bay < 4; bay++) {
                for (int leaf = -1; leaf <= 1; leaf += 2) {
                    side.addOrReplaceChild("fold" + bay + "_" + leaf, CubeListBuilder.create()
                            .texOffs(160 + leaf * s * 10, 52).addBox(-0.5F, 12.5F + leaf * 0.06F, -2F, 1F, 9F, 4F),
                            PartPose.offsetAndRotation(s * 1.03F, 0F, bay * 7F - 10.5F + leaf * 1.75F,
                                    0F, -s * leaf * 0.3F, 0F));
                }
            }
            for (int i = -2; i <= 2; i++) {
                side.addOrReplaceChild("pin" + i, CubeListBuilder.create()
                        .texOffs(130, 32).addBox(-1.5F, 12F, -1F, 3F, 10F, 2F)
                        .texOffs(142, 32).addBox(-2F, 10F, -1F, 4F, 3F, 2F),
                        PartPose.offset(0F, 0F, i * 6.9F));
            }
        }
        end(hull, "bow", -13F, 3.1415927F);
        end(hull, "stern", 15F, 0F);
        hull.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 102).addBox(-6F, -6F, -4F, 12F, 6F, 8F)
                .texOffs(42, 102).addBox(-6.5F, -9F, -4.5F, 13F, 3F, 9F)
                .texOffs(88, 102).addBox(-5.5F, -10F, -3.5F, 11F, 1F, 7F)
                .texOffs(126, 102).addBox(-1.5F, -8F, 3.7F, 3F, 4F, 1F),
                PartPose.offset(0F, 21.05F, -17F));

        oar(hull, "oar_left", 1);
        oar(hull, "oar_right", -1);
        return LayerDefinition.create(mesh, 256, 128);
    }

    // Both ends are built facing aft. Each rail climbs in the local plane of its panel.
    private static void end(PartDefinition hull, String name, float z, float yaw) {
        PartDefinition end = hull.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(106, 14).addBox(-11F, 21.05F, 0F, 22F, 2F, 3F)
                .texOffs(160, 14).addBox(-10F, 21.05F, 3F, 20F, 2F, 2F)
                .texOffs(206, 14).addBox(-9F, 21.05F, 5F, 18F, 2F, 3F)
                .texOffs(106, 0).addBox(-8F, 21.05F, 8F, 16F, 2F, 2F)
                .texOffs(160, 0).addBox(-6.5F, 20.8F, 10F, 13F, 2F, 2F)
                .texOffs(194, 0).addBox(-2.5F, 20.7F, 14F, 5F, 2F, 2F)
                .texOffs(210, 0).addBox(-4.5F, 20.85F, 12F, 9F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, z, 0F, yaw, 0F));
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition cheek = end.addOrReplaceChild("cheek" + s, CubeListBuilder.create()
                    .texOffs(0, 74).addBox(-1F, 11.8F, -0.6F, 2F, 11F, 12F),
                    PartPose.offsetAndRotation(s * 11.5F, 0F, 0F, 0F, -s * 0.3805F, 0F));
            cheek.addOrReplaceChild("rim", CubeListBuilder.create()
                    .texOffs(30, 74).addBox(-1.5F, 0F, -0.4F, 3F, 3F, 12F),
                    PartPose.offsetAndRotation(0F, 10.65F, 0F, 0.15F, 0F, 0F));
            PartDefinition tip = end.addOrReplaceChild("tip" + s, CubeListBuilder.create()
                    .texOffs(62, 74).addBox(-1F, 9.5F, -0.5F, 2F, 13F, 11F),
                    PartPose.offsetAndRotation(s * 7.5F, 0F, 10F, 0F, -s * 0.7853982F, 0F));
            tip.addOrReplaceChild("rim", CubeListBuilder.create()
                    .texOffs(90, 74).addBox(-1.5F, 0F, -0.4F, 3F, 5F, 10F),
                    PartPose.offsetAndRotation(0F, 9.1F, 0F, 0.41F, 0F, 0F));
        }
        end.addOrReplaceChild("stem", CubeListBuilder.create()
                .texOffs(122, 74).addBox(-1.5F, -15F, -2F, 3F, 15F, 4F),
                PartPose.offsetAndRotation(0.04F, 22.6F, 15.6F, -0.08F, 0F, 0F));
        end.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(138, 74).addBox(-1.5F, -9F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(0F, 8F, 16.85F, 0.19F, 0F, 0F));
        end.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(152, 74).addBox(-2F, -2F, -4F, 4F, 4F, 6F)
                .texOffs(174, 74).addBox(-1F, -0.5F, -7F, 2F, 2F, 4F)
                .texOffs(188, 74).addBox(-1F, -1.6F, 1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -1F, 15.2F, 0.41F, 0F, 0F));
    }

    private static void oar(PartDefinition hull, String name, int s) {
        hull.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(138, 102).addBox(s * 6F - 10F, -0.5F, -0.5F, 20F, 1F, 1F)
                .texOffs(182, 102).addBox(s * 19F - 4F, -0.55F, -2F, 8F, 1F, 4F),
                PartPose.offsetAndRotation(s * 11.5F, 9.6F, 4.5F, 0F, -s * 0.65F, s * 0.45F));
    }
}
