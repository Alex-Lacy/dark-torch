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
        // Alternating azimuths share a projected radius of 36 pixels.
        support(light, "east", 0F);
        spike(light, "riseA", 1.04719755F);
        support(light, "west", 2.0943951F);
        spike(light, "riseB", 3.14159265F);
        support(light, "south", 4.1887902F);
        spike(light, "riseC", 5.23598776F);
        PartDefinition pole = light.addOrReplaceChild("pole", CubeListBuilder.create(), PartPose.ZERO);
        shaft(pole, "zenith", 0F, 0.77702869F);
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

    // Local -Y follows the light. Adjacent lengths overlap and alternate by 45 degrees.
    private static void sliver(PartDefinition parent, String name, int u, float end,
                               float length, float width, float twist) {
        float inset = width * 0.5F - 1F;
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, 20)
                .addBox(-1F, -length * 0.5F - 5F, -1F, 2F, 10F, 2F,
                        new CubeDeformation(inset, length * 0.5F - 5F, inset)),
                PartPose.offsetAndRotation(0F, -end + length, 0F, 0F, twist - 0.39269908F, 0F));
    }

    // Extend back to the breast during birth. Retract to clear the black center.
    private static void root(PartDefinition parent, String name) {
        parent.addOrReplaceChild(name + "Root", CubeListBuilder.create().texOffs(0, 20)
                .addBox(-1F, 0F, -1F, 2F, 5F, 2F, new CubeDeformation(0.065F, 0F, 0.065F)),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0F, -0.39269908F, 0F));
    }

    private static void spike(PartDefinition light, String name, float azimuth) {
        PartDefinition spoke = light.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.rotation(0F, azimuth, 0F));
        shaft(spoke, name, 1.06369782F, 1F);
    }

    private static void shaft(PartDefinition spoke, String name, float angle, float length) {
        PartDefinition blade = spoke.addOrReplaceChild(name + "Blade", CubeListBuilder.create(),
                PartPose.rotation(0F, 0F, angle));
        PartDefinition tip = blade.addOrReplaceChild(name + "Tip", CubeListBuilder.create(),
                PartPose.ZERO.scaled(1F, length, 1F));
        root(tip, name);
        sliver(tip, name + "White", 8, 16F, 8F, 1.62F, 0.78539816F);
        sliver(tip, name + "Gold", 16, 25F, 10F, 1.16F, 0F);
        sliver(tip, name + "Edge", 24, 34F, 10F, 0.68F, 0.78539816F);
        sliver(tip, name + "Point", 32, 41.18252F, 8.18252F, 0.37F, 0F);
    }

    private static void support(PartDefinition light, String name, float azimuth) {
        PartDefinition spoke = light.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.rotation(0F, azimuth, 0F));
        PartDefinition beam = spoke.addOrReplaceChild(name + "Beam", CubeListBuilder.create(),
                PartPose.rotation(0F, 0F, 2.03444394F));
        root(beam, name);
        sliver(beam, name + "White", 8, 13.7F, 5.7F, 1.76F, 0.78539816F);
        // The fold sits 12 pixels out and 6 below the heart.
        PartDefinition fall = beam.addOrReplaceChild(name + "Fall", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -13.416408F, 0F, 0F, 0F, 0.49112518F));
        sliver(fall, name + "Cream", 40, 10F, 10.45F, 1.46F, 0F);
        sliver(fall, name + "Gold", 16, 21F, 12F, 1.04F, 0.78539816F);
        sliver(fall, name + "Edge", 24, 32F, 12F, 0.60F, 0F);
        sliver(fall, name + "Point", 32, 41.5372797F, 10.51F, 0.25F, 0.78539816F);
    }
}
