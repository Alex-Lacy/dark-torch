package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.fight.Rig;
import darktorch.relic.GoldenChain;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** The Golden Chain's staple, where you drove it in: an iron hoop, and the end of the chain lying beside it. Only whoever has the chain sees it. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ChainSight {
    private ChainSight() {}

    private static final String GOLD = "darktorch:fight/beaten_gold", IRON = "darktorch:fight/gilt_iron";

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;
        List<ItemStack> all = new ArrayList<>(Relics.worn(p));
        all.add(p.getMainHandItem());
        all.add(p.getOffhandItem());
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        for (ItemStack s : all) {
            BlockPos at = s.is(Relics.GOLDEN_CHAIN.get()) ? GoldenChain.staple(s) : null;
            if (at == null || at.distToCenterSqr(cam) > 64 * 64 || !mc.level.isLoaded(at)) continue;
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(at.getX() + 0.5 - cam.x, at.getY() + Math.max(0, mc.level.getBlockState(at).getShape(mc.level, at).max(net.minecraft.core.Direction.Axis.Y)) - cam.y, at.getZ() + 0.5 - cam.z);
            staple(mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)).submit(pose, event.getSubmitNodeCollector(), LightCoordsUtil.getLightCoords(mc.level, at.above()), false);
            pose.popPose();
            return;
        }
    }

    private static Rig staple(float time) {
        Rig r = new Rig();
        // Two legs and a bar, driven in a little crooked.
        r.push().turn(28).lean(3).box(IRON, -0.2, -0.06, -0.045, -0.11, 0.26, 0.045).box(IRON, 0.11, -0.06, -0.045, 0.2, 0.26, 0.045).box(IRON, -0.2, 0.26, -0.045, 0.2, 0.35, 0.045);
        // The first link stands up through it and pulls now and then, and the rest lie as they fell.
        float tug = Math.max(0, Mth.sin(time * 0.05f)) * 9;
        r.push().move(0, 0.17, 0).turn(90).nod(-58 + tug);
        link(r);
        r.pop().pop();
        double[][] lie = {{0.02, 0.35, 12, 0}, {0.1, 0.55, 70, 40}, {0.27, 0.66, 100, 8}, {0.42, 0.55, 150, 50}};
        for (double[] l : lie) {
            r.push().turn(28).move(l[0], 0.05, -l[1]).turn((float) l[2]).lean((float) l[3]);
            link(r);
            r.pop();
        }
        return r;
    }

    private static void link(Rig r) {
        r.box(GOLD, -0.09, -0.03, -0.15, -0.035, 0.03, 0.15).box(GOLD, 0.035, -0.03, -0.15, 0.09, 0.03, 0.15).box(GOLD, -0.035, -0.03, -0.15, 0.035, 0.03, -0.095).box(GOLD, -0.035, -0.03, 0.095, 0.035, 0.03, 0.15);
    }
}
