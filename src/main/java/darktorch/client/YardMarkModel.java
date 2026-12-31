// Written by tools/sculpt.py from tools/creatures/garden_yard_castle.py. Change that, not this.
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

/** This far, and nobody has gone further. */
public class YardMarkModel extends EntityModel<LivingEntityRenderState> {
    public YardMarkModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition stick = body.addOrReplaceChild("stick",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -13F, -0.5F, 1F, 13F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.10472F));
        stick.addOrReplaceChild("stick_fork",
                CubeListBuilder.create()
                        .texOffs(14, 0).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, -9F, 0F, 0F, 0F, -0.73304F));
        PartDefinition markRag = stick.addOrReplaceChild("mark_rag",
                CubeListBuilder.create()
                        .texOffs(4, 0).addBox(0F, 0F, -0.5F, 4F, 5F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0.4F, -12.2F, 0F, 0F, -0.45379F, 0.13963F));
        markRag.addOrReplaceChild("rag_end",
                CubeListBuilder.create()
                        .texOffs(30, 0).addBox(-0.1F, 0F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(4F, 0.4F, 0F, 0F, 1.0123F, 0.13963F));
        body.addOrReplaceChild("pebbles",
                CubeListBuilder.create()
                        .texOffs(18, 0).addBox(-2.6F, -2F, -1.4F, 3F, 2F, 3F)
                        .texOffs(40, 0).addBox(0.4F, -2F, -2F, 3F, 2F, 2F, new CubeDeformation(-0.1F))
                        .texOffs(50, 0).addBox(-0.6F, -1F, 0.8F, 3F, 1F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("line",
                CubeListBuilder.create()
                        .texOffs(16, 14).addBox(-9F, -0.6F, -0.5F, 18F, 1F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(0, 14).addBox(-10.4F, -1.4F, -1F, 2F, 1F, 2F, new CubeDeformation(0.3F))
                        .texOffs(8, 14).addBox(8.4F, -1.4F, -1F, 2F, 1F, 2F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
