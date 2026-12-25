package darktorch.client.king;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.KingOfTithesModel;
import darktorch.king.KingCloud;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One of the clouds of the King's robe, cut from his own model, out over the hall. */
final class KingCloudRenderer extends EntityRenderer<KingCloud, KingCloudRenderer.State> {
    private static final Identifier STORM = DarkTorchMod.id("textures/entity/chesed/king_of_tithes.png"), GOLD = DarkTorchMod.id("textures/entity/chesed/king_of_tithes_gold.png");
    private static final float SIZE = 2.6f;
    /** The clouds with lightning in them. */
    private static final int KINDS = 3;

    static final class State extends EntityRenderState {
        boolean gold;
        int kind;
        float age, left;
        Vec3 offset = Vec3.ZERO;
    }

    private static final class Cloud extends EntityModel<State> {
        private final int kind;

        Cloud(ModelPart cloud, int kind) {
            super(cloud, RenderTypes::entityTranslucent);
            this.kind = kind;
        }

        @Override
        public void setupAnim(State s) {
            resetPose();
            root().setPos(0, 0, 0);
            float seconds = s.ageInTicks / 20f;
            KingOfTithesModel.billow(root(), seconds, kind, 0);
            ModelPart rain = root().getChild("rain"), bolt = root().getChild("bolt");
            // Gold, it pours down to the floor; as storm, it only drips until its bolt is due, and then flickers.
            if (s.gold) {
                float pour = Mth.clamp((s.age - 22) / 6f, 0, 1) * Mth.clamp(s.left / 8f, 0, 1);
                rain.visible = pour > 0;
                rain.xRot = rain.zRot = 0;
                rain.xScale = rain.zScale = 1.5f;
                rain.yScale = 2.3f * pour;
            }
            bolt.visible = !s.gold && s.left < 12 && (int) s.left % 4 < 2;
        }
    }

    private final Cloud[] clouds = new Cloud[KINDS];

    KingCloudRenderer(EntityRendererProvider.Context context) {
        super(context);
        ModelPart storm = context.bakeLayer(KingClient.LAYER).getChild("storm");
        for (int i = 0; i < KINDS; i++) clouds[i] = new Cloud(storm.getChild("swirl" + i).getChild("cloud" + i), i);
    }

    @Override public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(KingCloud cloud, State s, float partial) {
        super.extractRenderState(cloud, s, partial);
        s.gold = cloud.gold();
        s.kind = s.gold ? 0 : cloud.getId() % KINDS;
        s.age = cloud.tickCount + partial;
        s.left = cloud.life() - s.age;
        s.offset = cloud.from().scale(1 - Mth.smoothstep(Mth.clamp(s.age / KingCloud.DRIFT, 0, 1)));
    }

    @Override protected AABB getBoundingBoxForCulling(KingCloud cloud, float partial) { return super.getBoundingBoxForCulling(cloud, partial).inflate(4, 8, 4).expandTowards(cloud.from()); }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(s.offset.x, s.offset.y, s.offset.z);
        // It grows as it leaves him, and thins away at the end.
        float size = SIZE * Mth.lerp(Mth.clamp(s.age / KingCloud.DRIFT, 0, 1), 0.45f, 1) * Mth.clamp(s.left / 5f, 0.05f, 1);
        pose.scale(-size, -size, size);
        Cloud model = clouds[s.kind];
        collector.submitModel(model, s, pose, model.renderType(s.gold ? GOLD : STORM), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }
}
