// Written by tools/sculpt.py from tools/creatures/garden_fledge_chick.py. Change that, not this.
// First-draft art by Opus: needs Astra review.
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

/** A chick of the loft, with every mark a chick may have. Whoever draws it hides those it has not. */
public class FledgeChickModel extends EntityModel<LivingEntityRenderState> {
    public FledgeChickModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bird = root.addOrReplaceChild("bird",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        bird.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(24, 56).addBox(-1.5F, 0F, -3.4F, 3F, 1F, 4F),
                PartPose.offset(2.4F, -1F, -1F));
        bird.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(38, 56).addBox(-1.5F, 0F, -3.4F, 3F, 1F, 4F),
                PartPose.offset(-2.4F, -1F, -1F));
        PartDefinition body = bird.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -4.5F, 0F));
        body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(84, 15).addBox(-5.5F, -6F, -4F, 11F, 5F, 8F)
                        .texOffs(0, 0).addBox(-4.5F, -7F, -4F, 9F, 7F, 8F)
                        .texOffs(34, 0).addBox(-4.5F, -6F, -5F, 9F, 5F, 10F),
                PartPose.offset(0F, 3.5F, 0F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create(),
                PartPose.offset(0F, -1.5F, -1F));
        PartDefinition skull = head.addOrReplaceChild("skull",
                CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-4.5F, -6F, -3F, 9F, 6F, 6F, new CubeDeformation(0.06F))
                        .texOffs(102, 0).addBox(-3.5F, -7F, -3F, 7F, 7F, 6F, new CubeDeformation(0.06F))
                        .texOffs(72, 0).addBox(-3.5F, -6F, -4F, 7F, 6F, 8F, new CubeDeformation(0.02F))
                        .texOffs(42, 62).addBox(-1.5F, -3.2F, -6F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        skull.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(52, 56).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F),
                PartPose.offset(3.1F, -3F, -3.15F));
        skull.addOrReplaceChild("eyelid_left",
                CubeListBuilder.create()
                        .texOffs(60, 56).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(2F, -3F, -2F));
        skull.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(68, 56).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F),
                PartPose.offset(-3.1F, -3F, -3.15F));
        skull.addOrReplaceChild("eyelid_right",
                CubeListBuilder.create()
                        .texOffs(76, 56).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-2F, -3F, -2F));
        PartDefinition wings1 = body.addOrReplaceChild("wings1",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        wings1.addOrReplaceChild("wings1_left",
                CubeListBuilder.create()
                        .texOffs(72, 41).addBox(0F, -2.5F, -1F, 6F, 5F, 2F),
                PartPose.offsetAndRotation(4.6F, -0.9F, -1.6F, 0F, -0.59341F, 0.069813F));
        wings1.addOrReplaceChild("wings1_right",
                CubeListBuilder.create()
                        .texOffs(88, 41).addBox(-6F, -2.5F, -1F, 6F, 5F, 2F),
                PartPose.offsetAndRotation(-4.6F, -0.9F, -1.6F, 0F, 0.59341F, -0.069813F));
        PartDefinition wings2 = body.addOrReplaceChild("wings2",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        wings2.addOrReplaceChild("wings2_left",
                CubeListBuilder.create()
                        .texOffs(104, 41).addBox(0F, -2.5F, -1F, 6F, 5F, 2F),
                PartPose.offsetAndRotation(3.8F, -3F, 0.4F, 0F, -0.48869F, -0.83776F));
        wings2.addOrReplaceChild("wings2_right",
                CubeListBuilder.create()
                        .texOffs(0, 49).addBox(-6F, -2.5F, -1F, 6F, 5F, 2F),
                PartPose.offsetAndRotation(-3.8F, -3F, 0.4F, 0F, 0.48869F, 0.83776F));
        PartDefinition wings3 = body.addOrReplaceChild("wings3",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        wings3.addOrReplaceChild("wings3_left",
                CubeListBuilder.create()
                        .texOffs(98, 49).addBox(0F, -2F, -1F, 6F, 4F, 2F),
                PartPose.offsetAndRotation(4.2F, 0.7F, 2.2F, 0F, -0.69813F, 0.38397F));
        wings3.addOrReplaceChild("wings3_right",
                CubeListBuilder.create()
                        .texOffs(0, 56).addBox(-6F, -2F, -1F, 6F, 4F, 2F),
                PartPose.offsetAndRotation(-4.2F, 0.7F, 2.2F, 0F, 0.69813F, -0.38397F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create(),
                PartPose.offset(0F, -0.4F, 4.6F));
        PartDefinition halo = head.addOrReplaceChild("halo",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -11F, 0F, 0.2618F, 0F, 0F));
        PartDefinition haloOwn = halo.addOrReplaceChild("halo_own",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        haloOwn.addOrReplaceChild("halo_own_0",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        haloOwn.addOrReplaceChild("halo_own_1",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        haloOwn.addOrReplaceChild("halo_own_2",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        haloOwn.addOrReplaceChild("halo_own_3",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        haloOwn.addOrReplaceChild("halo_own_4",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        haloOwn.addOrReplaceChild("halo_own_5",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        haloOwn.addOrReplaceChild("halo_own_6",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        haloOwn.addOrReplaceChild("halo_own_7",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition haloKept = halo.addOrReplaceChild("halo_kept",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        haloKept.addOrReplaceChild("halo_kept_0",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        haloKept.addOrReplaceChild("halo_kept_1",
                CubeListBuilder.create()
                        .texOffs(84, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        haloKept.addOrReplaceChild("halo_kept_2",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        haloKept.addOrReplaceChild("halo_kept_3",
                CubeListBuilder.create()
                        .texOffs(84, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        haloKept.addOrReplaceChild("halo_kept_4",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        haloKept.addOrReplaceChild("halo_kept_5",
                CubeListBuilder.create()
                        .texOffs(84, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        haloKept.addOrReplaceChild("halo_kept_6",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        haloKept.addOrReplaceChild("halo_kept_7",
                CubeListBuilder.create()
                        .texOffs(84, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition crooked = head.addOrReplaceChild("crooked",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(4F, -11.4F, 0F, 0.10472F, 0F, -0.48869F));
        PartDefinition crookedOwn = crooked.addOrReplaceChild("crooked_own",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_0",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_1",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_2",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_3",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_4",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_5",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_6",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        crookedOwn.addOrReplaceChild("crooked_own_7",
                CubeListBuilder.create()
                        .texOffs(52, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition crookedKept = crooked.addOrReplaceChild("crooked_kept",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_0",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_1",
                CubeListBuilder.create()
                        .texOffs(84, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_2",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_3",
                CubeListBuilder.create()
                        .texOffs(84, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_4",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_5",
                CubeListBuilder.create()
                        .texOffs(84, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.927F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_6",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        crookedKept.addOrReplaceChild("crooked_kept_7",
                CubeListBuilder.create()
                        .texOffs(84, 62).addBox(-3F, -1F, -7F, 6F, 2F, 2F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 5.4978F, 0F));
        PartDefinition cap = head.addOrReplaceChild("cap",
                CubeListBuilder.create(),
                PartPose.offset(0F, -7.5F, 0.5F));
        cap.addOrReplaceChild("cap_own",
                CubeListBuilder.create()
                        .texOffs(0, 15).addBox(-5.5F, -1.6F, -5.5F, 11F, 4F, 10F)
                        .texOffs(80, 29).addBox(-3.5F, -3.6F, -3.5F, 7F, 2F, 6F)
                        .texOffs(112, 62).addBox(-5.48F, 2.4F, -5.52F, 2F, 2F, 1F)
                        .texOffs(118, 62).addBox(-1F, 2.4F, -5.52F, 2F, 2F, 1F)
                        .texOffs(0, 67).addBox(3.48F, 2.4F, -5.52F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        cap.addOrReplaceChild("cap_kept",
                CubeListBuilder.create()
                        .texOffs(42, 15).addBox(-5.5F, -1.6F, -5.5F, 11F, 4F, 10F)
                        .texOffs(0, 41).addBox(-3.5F, -3.6F, -3.5F, 7F, 2F, 6F)
                        .texOffs(6, 67).addBox(-5.48F, 2.4F, -5.52F, 2F, 2F, 1F)
                        .texOffs(12, 67).addBox(-1F, 2.4F, -5.52F, 2F, 2F, 1F)
                        .texOffs(18, 67).addBox(3.48F, 2.4F, -5.52F, 2F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition shard = head.addOrReplaceChild("shard",
                CubeListBuilder.create(),
                PartPose.offset(-3.3F, -4.4F, -4.6F));
        shard.addOrReplaceChild("shard_own",
                CubeListBuilder.create()
                        .texOffs(16, 49).addBox(-3.2F, -4.4F, -0.6F, 6F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.34907F));
        shard.addOrReplaceChild("shard_own_side",
                CubeListBuilder.create()
                        .texOffs(30, 29).addBox(-1F, -3.4F, -0.4F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-1.7F, -0.4F, 0.4F, -0.24435F, 0F, 0F));
        shard.addOrReplaceChild("shard_kept",
                CubeListBuilder.create()
                        .texOffs(30, 49).addBox(-3.2F, -4.4F, -0.6F, 6F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.34907F));
        shard.addOrReplaceChild("shard_kept_side",
                CubeListBuilder.create()
                        .texOffs(42, 29).addBox(-1F, -3.4F, -0.4F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-1.7F, -0.4F, 0.4F, -0.24435F, 0F, 0F));
        shard.addOrReplaceChild("lid",
                CubeListBuilder.create()
                        .texOffs(32, 67).addBox(-1.5F, -0.5F, -0.6F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(6.6F, 0.4F, 0.3F, 0F, 0F, -0.34907F));
        tail.addOrReplaceChild("tail_stub",
                CubeListBuilder.create()
                        .texOffs(114, 49).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.31416F, 0F, 0F));
        PartDefinition tailCrescent = tail.addOrReplaceChild("tail_crescent",
                CubeListBuilder.create()
                        .texOffs(100, 62).addBox(-2.16F, -1F, -1F, 4F, 2F, 2F)
                        .texOffs(44, 49).addBox(-1F, -0.6F, -3.6F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -1.08F, 2.16F, -0.24435F, 0F, 0F));
        PartDefinition crescentLeft = tailCrescent.addOrReplaceChild("crescent_left",
                CubeListBuilder.create()
                        .texOffs(120, 41).addBox(-1F, -4F, -0.95F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.8F, 0.6F, 0F, 0F, 0F, 0.69813F));
        crescentLeft.addOrReplaceChild("crescent_horn_left",
                CubeListBuilder.create()
                        .texOffs(84, 56).addBox(-0.95F, -3F, -0.9F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, 0F, 0F, -1.0123F));
        PartDefinition crescentRight = tailCrescent.addOrReplaceChild("crescent_right",
                CubeListBuilder.create()
                        .texOffs(16, 56).addBox(-1F, -4F, -0.95F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.8F, 0.6F, 0F, 0F, 0F, -0.69813F));
        crescentRight.addOrReplaceChild("crescent_horn_right",
                CubeListBuilder.create()
                        .texOffs(92, 56).addBox(-0.95F, -3F, -0.9F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, 0F, 0F, 1.0123F));
        PartDefinition tailFish = tail.addOrReplaceChild("tail_fish",
                CubeListBuilder.create()
                        .texOffs(58, 49).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0.13963F, 0F, 0F));
        tailFish.addOrReplaceChild("fish_up",
                CubeListBuilder.create()
                        .texOffs(106, 29).addBox(-1F, -2F, 0F, 2F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 2.6F, 0.66323F, 0F, 0F));
        tailFish.addOrReplaceChild("fish_down",
                CubeListBuilder.create()
                        .texOffs(26, 41).addBox(-1F, -2F, 0F, 2F, 3F, 5F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0F, 0F, 2.6F, -0.55851F, 0F, 0F));
        PartDefinition tailWheat = tail.addOrReplaceChild("tail_wheat",
                CubeListBuilder.create()
                        .texOffs(40, 41).addBox(-1F, -1F, 0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0.66323F, 0F, 0F));
        tailWheat.addOrReplaceChild("wheat_ear",
                CubeListBuilder.create()
                        .texOffs(72, 49).addBox(-2F, -1.5F, 0F, 4F, 3F, 4F)
                        .texOffs(24, 67).addBox(-1F, -0.5F, 4F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 5.2F, -1.2566F, 0F, 0F));
        tail.addOrReplaceChild("tail_bob",
                CubeListBuilder.create()
                        .texOffs(100, 56).addBox(-2.5F, -1.5F, 0.5F, 5F, 3F, 2F)
                        .texOffs(88, 49).addBox(-1.5F, -2.5F, 0.53F, 3F, 5F, 2F)
                        .texOffs(56, 41).addBox(-1.47F, -1.47F, -0.5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(0F, -1.5F, -0.5F, 0.41888F, 0F, 0F));
        PartDefinition tailFan = tail.addOrReplaceChild("tail_fan",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, -0.45379F, 0F, 0F));
        tailFan.addOrReplaceChild("fan_0",
                CubeListBuilder.create()
                        .texOffs(122, 15).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0.24F, 0F, 0F, -0.87266F));
        tailFan.addOrReplaceChild("fan_1",
                CubeListBuilder.create()
                        .texOffs(122, 15).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0.12F, 0F, 0F, -0.43633F));
        tailFan.addOrReplaceChild("fan_2",
                CubeListBuilder.create()
                        .texOffs(122, 15).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        tailFan.addOrReplaceChild("fan_3",
                CubeListBuilder.create()
                        .texOffs(122, 15).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0.12F, 0F, 0F, 0.43633F));
        tailFan.addOrReplaceChild("fan_4",
                CubeListBuilder.create()
                        .texOffs(122, 15).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0.24F, 0F, 0F, 0.87266F));
        PartDefinition tailPlumes = tail.addOrReplaceChild("tail_plumes",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, -0.45379F, 0F, 0F));
        tailPlumes.addOrReplaceChild("plume_0",
                CubeListBuilder.create()
                        .texOffs(120, 29).addBox(-1.5F, -7F, -0.5F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.069813F, 0F, -0.5236F));
        tailPlumes.addOrReplaceChild("plume_1",
                CubeListBuilder.create()
                        .texOffs(120, 29).addBox(-1.5F, -7F, -0.5F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0.15F, -0.17453F, 0F, 0F));
        tailPlumes.addOrReplaceChild("plume_2",
                CubeListBuilder.create()
                        .texOffs(120, 29).addBox(-1.5F, -7F, -0.5F, 3F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.069813F, 0F, 0.5236F));
        PartDefinition tailStreamer = tail.addOrReplaceChild("tail_streamer",
                CubeListBuilder.create()
                        .texOffs(114, 56).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.76794F, 0F, 0F));
        PartDefinition streamer1 = tailStreamer.addOrReplaceChild("streamer_1",
                CubeListBuilder.create()
                        .texOffs(0, 62).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 3.7F, -0.24435F, 0F, 0F));
        PartDefinition streamer2 = streamer1.addOrReplaceChild("streamer_2",
                CubeListBuilder.create()
                        .texOffs(14, 62).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3.7F, -0.59341F, 0F, 0F));
        streamer2.addOrReplaceChild("streamer_3",
                CubeListBuilder.create()
                        .texOffs(28, 62).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, 0F, 3.7F, -0.62832F, 0F, 0F));
        tail.addOrReplaceChild("tail_feather",
                CubeListBuilder.create()
                        .texOffs(54, 29).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 8F),
                PartPose.offsetAndRotation(0F, 0F, -0.5F, 0.55851F, 0.43633F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
