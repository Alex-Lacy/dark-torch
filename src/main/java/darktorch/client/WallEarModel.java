// Written by tools/sculpt.py from tools/creatures/archive.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Set into the plaster of a corridor, and easy to miss. */
public class WallEarModel extends EntityModel<LivingEntityRenderState> {
    public WallEarModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition ear = body.addOrReplaceChild("ear",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -5F, -1F, 8F, 10F, 2F),
                PartPose.offset(0F, -9F, 8F));
        PartDefinition shell = ear.addOrReplaceChild("shell",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, -1F));
        shell.addOrReplaceChild("bowl",
                CubeListBuilder.create()
                        .texOffs(22, 19).addBox(-3F, -1.5F, 0F, 6F, 3F, 1F),
                PartPose.offsetAndRotation(0.6F, -4.9F, -0.1F, 0F, 0F, 0.10472F));
        shell.addOrReplaceChild("base",
                CubeListBuilder.create()
                        .texOffs(36, 19).addBox(-2.5F, -1.5F, 0F, 5F, 3F, 1F),
                PartPose.offsetAndRotation(-0.6F, 4.6F, -0.13F, 0F, 0F, 0.27925F));
        shell.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(42, 12).addBox(-3F, -1F, 0F, 6F, 2F, 3F),
                PartPose.offsetAndRotation(0.65F, -6.25F, -2.6F, 0F, 0F, 0.087266F));
        shell.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-1F, -2F, 0F, 2F, 4F, 3F),
                PartPose.offsetAndRotation(-2.74F, -5.12F, -2.32F, 0F, 0F, 0.71558F));
        shell.addOrReplaceChild("rim",
                CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-1F, -2.5F, 0F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(4F, -4.46F, -2.78F, 0F, 0F, -0.55851F));
        shell.addOrReplaceChild("helix",
                CubeListBuilder.create()
                        .texOffs(30, 0).addBox(-1F, -2.5F, 0F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(4.48F, -0.78F, -2.7F, 0F, 0F, 0.2618F));
        shell.addOrReplaceChild("sweep",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-1F, -2.5F, 0F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(2.83F, 3.07F, -2.57F, 0F, 0F, 0.59341F));
        shell.addOrReplaceChild("lobe",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-2F, -2F, 0F, 4F, 4F, 3F),
                PartPose.offsetAndRotation(-0.49F, 5.53F, -2.42F, 0F, 0F, 0.38397F));
        shell.addOrReplaceChild("fold",
                CubeListBuilder.create()
                        .texOffs(14, 12).addBox(-1F, -2.5F, 0F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(1.62F, -1.25F, -1.89F, 0F, 0F, 0.27925F));
        shell.addOrReplaceChild("fork",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-1F, -1.5F, 0F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.22F, -3.58F, -1.78F, 0F, 0F, -0.71558F));
        shell.addOrReplaceChild("spur",
                CubeListBuilder.create()
                        .texOffs(8, 19).addBox(-0.5F, -1.5F, 0F, 1F, 3F, 2F),
                PartPose.offsetAndRotation(2.47F, -3.63F, -1.69F, 0F, 0F, 0.36652F));
        shell.addOrReplaceChild("bridge",
                CubeListBuilder.create()
                        .texOffs(22, 12).addBox(-1F, -2F, 0F, 2F, 4F, 3F),
                PartPose.offsetAndRotation(0.1F, 2.85F, -2.16F, 0F, 0F, 0.73304F));
        shell.addOrReplaceChild("tragus",
                CubeListBuilder.create()
                        .texOffs(32, 12).addBox(-1F, -2F, 0F, 2F, 4F, 3F),
                PartPose.offsetAndRotation(-3.34F, 1.12F, -2.68F, 0F, 0F, -0.24435F));
        PartDefinition hole = ear.addOrReplaceChild("hole",
                CubeListBuilder.create()
                        .texOffs(14, 19).addBox(-1.5F, -2F, 0F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(-1.16F, 0.21F, -1.28F, 0F, 0F, 0.15708F));
        hole.addOrReplaceChild("reed",
                CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-0.5F, -1F, -0.3F, 1F, 2F, 1F),
                PartPose.offset(0F, 0F, -0.1F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
