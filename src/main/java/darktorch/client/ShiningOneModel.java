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

public class ShiningOneModel extends EntityModel<LivingEntityRenderState> {
    public ShiningOneModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition light = mesh.getRoot().addOrReplaceChild("light",
                CubeListBuilder.create(), PartPose.offset(0F, -16F, 0F));
        PartDefinition core = light.addOrReplaceChild("core",
                CubeListBuilder.create().texOffs(40, 0).addBox(-2F, -2F, -2F, 4F, 4F, 4F, new CubeDeformation(0.32F)), PartPose.ZERO);
        plate(core, "meridian", 0F, 0F);
        plate(core, "cross", 0F, 1.5707963F);
        plate(core, "equator", 1.5707963F, 0F);
        ring(light, "inner", 11F, 0.22F);
        ring(light, "outer", 14.5F, -0.22F);
        ray(light, "dawn", 0.2617994F);
        ray(light, "dusk", -2.8797933F);
        ray(light, "noon", 1.8325957F);
        ray(light, "night", -0.2617994F);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void plate(PartDefinition core, String name, float x, float y) {
        core.addOrReplaceChild(name, CubeListBuilder.create().texOffs(0, 0)
                .addBox(-8.5F, -8.5F, -0.5F, 17F, 17F, 1F, new CubeDeformation(0F, 0F, -0.42F)),
                PartPose.rotation(x, y, 0F));
    }

    private static void ring(PartDefinition light, String name, float radius, float tilt) {
        PartDefinition spin = light.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rim = spin.addOrReplaceChild(name + "Tilt", CubeListBuilder.create(),
                PartPose.rotation(tilt, 0F, 0F));
        for (int i = 0; i < 14; i++) {
            float angle = i * 0.44879895F;
            PartDefinition anchor = rim.addOrReplaceChild(name + "Anchor" + i, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(radius * (float) Math.sin(angle), 0F,
                            radius * (float) Math.cos(angle), 0F, angle, 0F));
            anchor.addOrReplaceChild(name + i, CubeListBuilder.create().texOffs(40, 10)
                    .addBox(-3.5F, -0.5F, -0.5F, 7F, 1F, 1F), PartPose.ZERO.scaled(radius * 0.066F, 0.22F, 0.22F));
        }
    }

    private static void ray(PartDefinition light, String name, float direction) {
        PartDefinition spoke = light.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.rotation(0F, direction, 0F));
        PartDefinition beam = spoke.addOrReplaceChild(name + "Beam", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-1.5F, -15F, -1.5F, 3F, 8F, 3F, new CubeDeformation(-0.34F, 0F, -0.34F))
                .texOffs(28, 20).addBox(-1F, -25F, -1F, 2F, 10F, 2F, new CubeDeformation(-0.09F, 0F, -0.09F)),
                PartPose.rotation(0F, 0F, 0.922F));
        // The white root retracts into the star as the light rises.
        beam.addOrReplaceChild(name + "Root", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-2F, 0F, -2F, 4F, 2F, 4F, new CubeDeformation(-0.55F, 0F, -0.55F)),
                PartPose.offset(0F, -7F, 0F));
        beam.addOrReplaceChild(name + "Fall", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-1F, -0.65F, -1F, 2F, 13F, 2F, new CubeDeformation(-0.08F, 0F, -0.08F))
                .texOffs(8, 34).addBox(-1F, 12.35F, -1F, 2F, 16F, 2F, new CubeDeformation(-0.31F, 0F, -0.31F))
                .texOffs(16, 34).addBox(-0.5F, 28.35F, -0.5F, 1F, 16F, 1F)
                .texOffs(20, 34).addBox(-0.5F, 43.84328F, -0.5F, 1F, 14F, 1F, new CubeDeformation(-0.26F, -0.50672F, -0.26F)),
                PartPose.offsetAndRotation(0F, -25F, 0F, 0F, 0F, -1.205915F));
    }
}
