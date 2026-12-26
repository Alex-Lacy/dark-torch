package darktorch.client.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.PitchBlock;
import darktorch.abyss.Tiferet;
import darktorch.fight.Lilith;
import darktorch.fight.Prop;
import darktorch.fight.Watch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/**
 * The dark she brings. The fires round her altar go out from a long way off inward, and come back from the middle outward, and what burns in
 * her fight lights the ground: but only on this screen. In the world nothing has changed, so nothing there can be left changed.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class LilithDark {
    private LilithDark() {}

    private static final int REACH = 104, EACH = 260;
    /** What each place was before, and is again afterwards. */
    private static final Map<BlockPos, BlockState> WAS = new HashMap<>();
    /** Where there's a light now that isn't there in the world. */
    private static final Map<BlockPos, Integer> LIT = new HashMap<>();
    private static List<BlockPos> toGo = List.of();
    private static int went;
    private static @Nullable ClientLevel in;
    private static @Nullable Lilith of;
    private static Vec3 middle = Vec3.ZERO;
    private static boolean pressed;
    /** From 0 to 1: how much of what shines a long way off is gone. */
    private static float gone;

    public static float gone() {
        return gone;
    }

    private static boolean sees(Lilith l) {
        return l.act() != Lilith.Act.WAITS && l.deathTime == 0 || l.deathTime > 0;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != in) {
            in = mc.level;
            WAS.clear();
            LIT.clear();
            toGo = List.of();
            of = null;
            gone = 0;
        }
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        Lilith l = of != null && !of.isRemoved() ? of : null;
        if (l == null && mc.level.getGameTime() % 5 == 0) for (var e : mc.level.entitiesForRendering()) if (e instanceof Lilith q && sees(q)) l = q;
        LilithBody.here(l);
        if (l != null && of != l) begins(mc.level, l);
        of = l;
        gone = Math.clamp(gone + (l != null ? 0.01f : -0.02f), 0, 1);
        if (l != null) goes(mc.level, l);
        else if (!WAS.isEmpty() || !LIT.isEmpty()) comes(mc.level);
        boolean down = mc.options.keyUse.isDown() && l != null && mc.getCameraEntity() instanceof Prop p && p.kind().equals("eye");
        if (down != pressed) {
            pressed = down;
            if (mc.getConnection() != null && mc.getConnection().hasChannel(Watch.Flare.TYPE)) ClientPacketDistributor.sendToServer(new Watch.Flare(down));
        }
    }

    /** Everything that burns round there, furthest first. */
    private static void begins(ClientLevel level, Lilith l) {
        middle = new Vec3(l.getX(), l.ground(), l.getZ());
        List<BlockPos> all = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int x0 = (int) middle.x, z0 = (int) middle.z, y0 = (int) Math.floor(middle.y);
        for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) {
            if (x * x + z * z > REACH * REACH || !level.hasChunk(x0 + x >> 4, z0 + z >> 4)) continue;
            int top = Math.min(y0 + 6, level.getHeight(Heightmap.Types.WORLD_SURFACE, x0 + x, z0 + z));
            for (int y = top; y >= y0 - 3; y--) if (dark(level.getBlockState(p.set(x0 + x, y, z0 + z))) != null) all.add(p.immutable());
        }
        all.sort(java.util.Comparator.comparingDouble(b -> -b.distToCenterSqr(middle)));
        toGo = all;
        went = 0;
    }

    /** What a fire is when it's out, or null for what isn't one. */
    private static @Nullable BlockState dark(BlockState s) {
        if (s.is(AbyssBlocks.BURNING_PITCH.get())) return AbyssBlocks.PITCH.get().defaultBlockState().setValue(PitchBlock.FACING, s.getValue(PitchBlock.FACING));
        if (s.is(AbyssBlocks.FIRE_BOWL.get())) return Blocks.CAULDRON.defaultBlockState();
        return null;
    }

    private static void put(ClientLevel level, BlockPos at, BlockState s) {
        level.setBlock(at, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_IMMEDIATE);
    }

    private static void goes(ClientLevel level, Lilith l) {
        // Over her coming, from the horizon in; at once for somebody who arrives later.
        int due = l.act() == Lilith.Act.COMES ? (int) (toGo.size() * Math.clamp(l.age(0) / Math.max(1, l.takes() - 60), 0, 1)) : toGo.size();
        for (int k = 0; k < EACH && went < due; k++) {
            BlockPos at = toGo.get(went++);
            BlockState is = level.getBlockState(at), out = dark(is);
            if (out == null) continue;
            WAS.put(at, is);
            put(level, at, out);
        }
        // What burns in the fight.
        Map<BlockPos, Integer> now = new HashMap<>();
        Set<BlockPos> burning = new HashSet<>();
        for (Prop p : level.getEntitiesOfClass(Prop.class, l.getBoundingBox().inflate(80), p -> p.owner() == l)) switch (p.kind()) {
            case "candle" -> {
                int how = p.state() & 3;
                if (how == Lilith.BURNS || how == Lilith.FLARES) now.put(BlockPos.containing(p.position().add(0, 1.6, 0)), how == Lilith.FLARES ? 15 : 13);
            }
            case "stub" -> now.put(BlockPos.containing(p.position().add(0, 0.6, 0)), 9);
            case "pitch" -> {
                if (level.getGameTime() % 4 == 0) for (BlockPos at : WAS.keySet()) if (at.distToCenterSqr(p.position()) < 3.6 * 3.6) burning.add(at);
            }
            default -> {}
        }
        // What anybody carries lights the ground round them, as far as it counts for.
        if (l.form() < 2 && !l.quenched()) for (var q : level.players()) if (!q.isSpectator() && Tiferet.carriesLight(q)) now.put(BlockPos.containing(q.position().add(0, 1.2, 0)), 13);
        // Eyes get used to the dark, a little.
        if (Minecraft.getInstance().player instanceof Player me) now.putIfAbsent(BlockPos.containing(me.position().add(0, 1.2, 0)), 9);
        // The gem's own light, wherever her head is.
        if (l.form() == 2 && l.deathTime == 0) {
            Vec3 f = Vec3.directionFromRotation(0, l.getYRot());
            now.put(BlockPos.containing(l.position().add(f.scale(l.lies() ? 5 : 4)).add(0, l.lies() ? 2.2 : 3, 0)), 13);
        }
        for (var e : List.copyOf(LIT.entrySet())) if (!e.getValue().equals(now.get(e.getKey()))) {
            if (level.getBlockState(e.getKey()).is(Blocks.LIGHT)) put(level, e.getKey(), Blocks.AIR.defaultBlockState());
            LIT.remove(e.getKey());
        }
        now.forEach((at, bright) -> {
            if (LIT.containsKey(at) || !level.getBlockState(at).isAir()) return;
            LIT.put(at, bright);
            put(level, at, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, bright));
        });
        if (level.getGameTime() % 4 == 0) WAS.forEach((at, was) -> {
            if (!was.is(AbyssBlocks.BURNING_PITCH.get())) return;
            boolean lit = level.getBlockState(at).is(AbyssBlocks.BURNING_PITCH.get());
            if (lit != burning.contains(at)) put(level, at, lit ? dark(was) : was);
        });
    }

    /** From the middle out. */
    private static void comes(ClientLevel level) {
        LIT.keySet().forEach(at -> {
            if (level.getBlockState(at).is(Blocks.LIGHT)) put(level, at, Blocks.AIR.defaultBlockState());
        });
        LIT.clear();
        int k = 0;
        for (int i = toGo.size() - 1; i >= 0 && k < EACH / 2; i--) {
            BlockState was = WAS.remove(toGo.get(i));
            if (was == null) continue;
            k++;
            BlockState is = level.getBlockState(toGo.get(i));
            if (is.is(AbyssBlocks.PITCH.get()) || is.is(Blocks.CAULDRON)) put(level, toGo.get(i), was);
        }
        if (k == 0) WAS.clear();
    }
}
