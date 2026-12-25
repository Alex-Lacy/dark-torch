// Written by tools/sculpt.py from tools/creatures/upper_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** One of seven, with the eyes of a man. */
public class UnkindRavenModel extends EntityModel<LivingEntityRenderState> {
    public UnkindRavenModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -4F, -6F, 8F, 8F, 12F)
                        .texOffs(40, 0).addBox(-3F, -5F, -4F, 6F, 10F, 9F),
                PartPose.offsetAndRotation(0F, -9F, 0F, -0.27925F, 0F, 0F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(70, 0).addBox(-3.5F, -6F, -6F, 7F, 7F, 7F)
                        .texOffs(0, 46).addBox(-2F, -7F, -4F, 4F, 2F, 6F)
                        .texOffs(104, 20).addBox(-3F, 0F, -5F, 6F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -3F, -6F, 0.27925F, 0F, 0F));
        head.addOrReplaceChild("beak",
                CubeListBuilder.create()
                        .texOffs(92, 34).addBox(-1.5F, -1F, -7F, 3F, 2F, 7F)
                        .texOffs(44, 46).addBox(-1F, 0F, -9F, 2F, 2F, 3F),
                PartPose.offset(0F, -3F, -6F));
        head.addOrReplaceChild("beak_low",
                CubeListBuilder.create()
                        .texOffs(112, 34).addBox(-1F, 0F, -6F, 2F, 1F, 6F),
                PartPose.offset(0F, -1F, -6F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(20, 46).addBox(-0.4F, -1.5F, -2F, 1F, 3F, 4F),
                PartPose.offset(3.5F, -3.5F, -3.5F));
        PartDefinition wingLeft = trunk.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(0, 20).addBox(0F, -0.5F, -2F, 13F, 1F, 13F)
                        .texOffs(54, 46).addBox(0F, -1F, -3F, 13F, 2F, 2F),
                PartPose.offset(4F, -3F, -3F));
        wingLeft.addOrReplaceChild("tip_left",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(0F, -0.5F, -2F, 12F, 1F, 11F),
                PartPose.offset(13F, 0F, 0F));
        trunk.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(124, 20).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F)
                        .texOffs(84, 46).addBox(-1.5F, 5F, -2.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(2F, 4F, 1F, 0.27925F, 0F, 0F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(30, 46).addBox(-0.4F, -1.5F, -2F, 1F, 3F, 4F),
                PartPose.offset(-3.5F, -3.5F, -3.5F));
        PartDefinition wingRight = trunk.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(52, 20).addBox(-13F, -0.5F, -2F, 13F, 1F, 13F)
                        .texOffs(96, 46).addBox(-13F, -1F, -3F, 13F, 2F, 2F),
                PartPose.offset(-4F, -3F, -3F));
        wingRight.addOrReplaceChild("tip_right",
                CubeListBuilder.create()
                        .texOffs(46, 34).addBox(-12F, -0.5F, -2F, 12F, 1F, 11F),
                PartPose.offset(-13F, 0F, 0F));
        trunk.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(40, 46).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F)
                        .texOffs(0, 54).addBox(-1.5F, 5F, -2.5F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(-2F, 4F, 1F, 0.27925F, 0F, 0F));
        trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 10F),
                PartPose.offsetAndRotation(0F, -1F, 6F, -0.10472F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
