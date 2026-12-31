// Written by tools/sculpt.py from tools/creatures/garden_yard_hoop.py. Change that, not this.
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

/** Four sticks, bent round and pegged. */
public class YardHoopModel extends EntityModel<LivingEntityRenderState> {
    public YardHoopModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hoop = body.addOrReplaceChild("hoop",
                CubeListBuilder.create(),
                PartPose.offset(0F, -6.4F, 0F));
        hoop.addOrReplaceChild("bit0",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, 0F));
        hoop.addOrReplaceChild("bit1",
                CubeListBuilder.create()
                        .texOffs(10, 0).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F, new CubeDeformation(-0.02F))
                        .texOffs(40, 8).addBox(-1F, -6.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.3927F, 0F, 0F));
        hoop.addOrReplaceChild("bit2",
                CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.7854F, 0F, 0F));
        hoop.addOrReplaceChild("bit3",
                CubeListBuilder.create()
                        .texOffs(30, 0).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F, new CubeDeformation(-0.02F))
                        .texOffs(46, 8).addBox(-1F, -6.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.1781F, 0F, 0F));
        hoop.addOrReplaceChild("bit4",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        hoop.addOrReplaceChild("bit5",
                CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.9635F, 0F, 0F));
        hoop.addOrReplaceChild("bit6",
                CubeListBuilder.create()
                        .texOffs(0, 4).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.3562F, 0F, 0F));
        hoop.addOrReplaceChild("bit7",
                CubeListBuilder.create()
                        .texOffs(10, 4).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.7489F, 0F, 0F));
        hoop.addOrReplaceChild("bit8",
                CubeListBuilder.create()
                        .texOffs(20, 4).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.1416F, 0F, 0F));
        hoop.addOrReplaceChild("bit9",
                CubeListBuilder.create()
                        .texOffs(30, 4).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.5343F, 0F, 0F));
        hoop.addOrReplaceChild("bit10",
                CubeListBuilder.create()
                        .texOffs(40, 4).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 3.927F, 0F, 0F));
        hoop.addOrReplaceChild("bit11",
                CubeListBuilder.create()
                        .texOffs(50, 4).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.3197F, 0F, 0F));
        hoop.addOrReplaceChild("bit12",
                CubeListBuilder.create()
                        .texOffs(0, 8).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 4.7124F, 0F, 0F));
        hoop.addOrReplaceChild("bit13",
                CubeListBuilder.create()
                        .texOffs(10, 8).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.1051F, 0F, 0F));
        hoop.addOrReplaceChild("bit14",
                CubeListBuilder.create()
                        .texOffs(20, 8).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.4978F, 0F, 0F));
        hoop.addOrReplaceChild("bit15",
                CubeListBuilder.create()
                        .texOffs(30, 8).addBox(-1F, -6.4F, -1.5F, 2F, 1F, 3F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 5.8905F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
