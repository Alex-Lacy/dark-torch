package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Echoes;
import darktorch.abyss.Slabs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Hod's echoes as they come: a ring on the place, closing, and then the white outline of the blow going through it. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class EchoSight {
    private EchoSight() {}

    /** How long the outline of the swing itself takes, and how long it hangs there after, in ticks. */
    private static final float SWING = 6, HANGS = 7;
    private static final int PIECES = 22;

    private static final class Coming {
        final Echoes.Shown what;
        int age;

        Coming(Echoes.Shown what) {
            this.what = what;
        }
    }

    private static final List<Coming> COMING = new ArrayList<>();

    static {
        Echoes.shown = s -> {
            if (COMING.size() < 60) COMING.add(new Coming(s));
        };
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) COMING.clear();
        if (!mc.isPaused()) COMING.removeIf(c -> ++c.age > Echoes.WARNS + HANGS);
    }

    /** Before the game counts the swing: afterwards there's no telling how hard it would have been. */
    @SubscribeEvent
    public static void swing(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (!event.isAttack() || p == null || p.level().dimension() != Abyss.LEVEL || p.getAttackStrengthScale(0) < 0.98f || Slabs.slabAt(p.getBlockX(), p.getBlockZ()) != AbyssMap.HOD) return;
        HitResult at = mc.hitResult;
        boolean nothing = at == null || at.getType() == HitResult.Type.MISS;
        if (at instanceof BlockHitResult b && at.getType() == HitResult.Type.BLOCK) {
            // Digging isn't swinging. A wall that won't be dug is only hit.
            BlockPos pos = b.getBlockPos();
            nothing = p.level().getBlockState(pos).getDestroySpeed(p.level(), pos) < 0;
        }
        if (nothing) ClientPacketDistributor.sendToServer(new Echoes.Swung());
    }

    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (COMING.isEmpty() || mc.level == null) return;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.GLOW, (pose, out) -> {
            for (Coming c : COMING) one(pose, out, c.what, eye, c.age + part);
        });
    }

    private static void one(PoseStack.Pose pose, VertexConsumer out, Echoes.Shown s, Vec3 eye, float t) {
        float most = s.faint() ? 0.4f : 0.85f, left = Echoes.WARNS - t;
        Vec3 way = s.to().subtract(s.from()), flat = new Vec3(way.x, 0, way.z);
        flat = flat.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : flat.normalize();
        Vec3 to = s.to().subtract(eye), side = new Vec3(-flat.z, 0, flat.x);
        if (left > 0) {
            // It closes on the place, so that anyone can tell when as well as where.
            double r = 0.35 + left * 0.055, thick = 0.05 + 0.04 * (1 - left / Echoes.WARNS);
            float a = most * 0.75f * Math.min(1, t / 8);
            ring(pose, out, to.add(0, -0.85, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), r, thick, 0, Math.PI * 2, a, a);
        }
        if (left > SWING) return;
        // A blade's edge going across, high on one side to low on the other, through the middle of the place.
        float gone = Math.clamp((SWING - left) / SWING, 0, 1), fade = left > 0 ? 1 : Math.clamp(1 + left / HANGS, 0, 1);
        Vec3 up = new Vec3(0, 1, 0).add(side.scale(0.45)).normalize(), across = side.subtract(new Vec3(0, 0.45, 0)).normalize();
        Vec3 hub = to.subtract(flat.scale(1.5));
        double from = -1.15, till = from + 2.3 * gone;
        ring(pose, out, hub, flat, across, 1.55, 0.34, from, till, 0.05f * fade, most * fade);
        ring(pose, out, hub.add(up.scale(0.02)), flat, across, 1.88, 0.05, from, till, 0.25f * fade, most * fade);
    }

    /** Part of a flat ring, brighter toward its end. Seen from both sides. */
    private static void ring(PoseStack.Pose pose, VertexConsumer out, Vec3 at, Vec3 u, Vec3 v, double r, double thick, double from, double till, float dim, float bright) {
        for (int k = 0; k < PIECES; k++) {
            double a = from + (till - from) * k / PIECES, b = from + (till - from) * (k + 1) / PIECES;
            float x = dim + (bright - dim) * k / PIECES, y = dim + (bright - dim) * (k + 1) / PIECES;
            Vec3 pa = u.scale(Math.cos(a)).add(v.scale(Math.sin(a))), pb = u.scale(Math.cos(b)).add(v.scale(Math.sin(b)));
            Vec3 a0 = at.add(pa.scale(r)), a1 = at.add(pa.scale(r + thick)), b0 = at.add(pb.scale(r)), b1 = at.add(pb.scale(r + thick));
            for (Vec3[] q : new Vec3[][] {{a0, a1, b1, b0}, {b0, b1, a1, a0}}) for (Vec3 p : q) AbyssSky.vertex(pose, out, p.x, p.y, p.z, 236, 240, 248, p == a0 || p == a1 ? x : y);
        }
    }
}
