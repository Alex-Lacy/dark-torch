package darktorch.relic;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Slabs;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Golden Chain (relics/build-entries/10-yesod.md, a draft AL likes; built on its own text because the four agreed Links make
 * it and are no use without it). Staple it to a block in a camp's light. From up to three floors below, hold its key: after 5
 * seconds you are drawn up to the staple, with everything within 3 blocks (players only if they sneak). The haul spends the
 * staple. You rise too fast: a heart for each veil and every floor's curse at once. No use outside the Abyss.
 */
public final class GoldenChain extends RelicItem implements RelicItem.Power {
    GoldenChain(Properties properties) {
        super(properties, Grade.ATZILUTH, true);
    }

    public static final int FLOORS = 3, HAUL = 5 * 20, SET = 2 * 20;
    static final double LIGHT = 16, WITH = 3;
    private static final String STAPLE = "Staple", SLAB = "Slab";

    public static @Nullable BlockPos staple(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d == null ? null : d.copyTag().read(STAPLE, BlockPos.CODEC).orElse(null);
    }

    static void staple(ItemStack s, @Nullable BlockPos at, int slab) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        CompoundTag t = d == null ? new CompoundTag() : d.copyTag();
        if (at == null) {
            t.remove(STAPLE);
            t.remove(SLAB);
        } else {
            t.store(STAPLE, BlockPos.CODEC, at);
            t.putInt(SLAB, slab);
        }
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
    }

    /**
     * How far down a slab's floor is, counted in floors: Malkuth's three slabs (the two empty ones over it and its own) are one floor, the
     * next below Yesod (Balance, 28 Dec). So from Malkuth three floors reach Netzach, and climbing to Yesod is one veil.
     */
    public static int floor(int slab) {
        return Math.min(slab, darktorch.abyss.AbyssMap.FALL);
    }

    /** The slab whose veil is passed climbing out of a floor. */
    private static int slab(int floor) {
        return floor >= darktorch.abyss.AbyssMap.FALL ? darktorch.abyss.AbyssMap.MALKUTH : floor;
    }

    static int slabOf(Vec3 at) {
        return Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z));
    }

    /** Whether a block is in a camp's light. */
    public static boolean lit(ServerLevel level, BlockPos at) {
        if (level.dimension() != Abyss.LEVEL) return false;
        Vec3 c = Vec3.atCenterOf(at), v = Slabs.virtual(c);
        return AbyssLight.lamp(AbyssLight.map(level), slabOf(c), v.x, v.y, v.z, LIGHT) != null;
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        if (!(c.getLevel() instanceof ServerLevel level) || c.getPlayer() == null) return InteractionResult.SUCCESS;
        Player p = c.getPlayer();
        if (!lit(level, c.getClickedPos()) || !level.mayInteract(p, c.getClickedPos())) {
            p.sendOverlayMessage(Component.translatable("item.darktorch.golden_chain.unlit"));
            return InteractionResult.FAIL;
        }
        staple(c.getItemInHand(), c.getClickedPos().immutable(), slabOf(Vec3.atCenterOf(c.getClickedPos())));
        level.playSound(null, c.getClickedPos(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.2f, 0.8f);
        p.sendOverlayMessage(Component.translatable("item.darktorch.golden_chain.stapled"));
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        return false;
    }

    /** Held: the haul begins, and comes in 5 seconds from the first press. */
    @Override
    public boolean hold(ServerPlayer p, ItemStack stack) {
        BlockPos at = staple(stack);
        int here = floor(slabOf(p.position())), there = at == null ? -1 : floor(slabOf(Vec3.atCenterOf(at)));
        if (at == null || p.level().dimension() != Abyss.LEVEL || there >= here || here - there > FLOORS) {
            p.level().playSound(null, p.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 1, 1.4f);
            return false;
        }
        HAULS.put(p.getUUID(), new Haul(at, p.level().getGameTime() + HAUL - SET, p.position()));
        p.level().playSound(null, p.blockPosition(), SoundEvents.CHAIN_STEP, SoundSource.PLAYERS, 1.4f, 0.6f);
        return true;
    }

    record Haul(BlockPos to, long at, Vec3 from) {}

    private static final DustParticleOptions LINK = new DustParticleOptions(0xF2C14E, 1.1f);
    private static final Map<UUID, Haul> HAULS = new HashMap<>();

    /** Every tick: a haul that's due happens, unless they've walked away from where they stood. */
    static void tick(ServerPlayer p) {
        Haul h = HAULS.get(p.getUUID());
        if (h == null) return;
        if (p.position().distanceTo(h.from) > 1.5) {
            HAULS.remove(p.getUUID());
            return;
        }
        if (p.level().getGameTime() < h.at) {
            // It winds up round them, faster as it takes the strain.
            long left = h.at - p.level().getGameTime();
            double way = Math.max(0, 1 - left / (double) (HAUL - SET)), round = way * way * 26, high = way * 5 % 1 * 2.4;
            for (int i = 0; i < 2; i++)
                p.level().sendParticles(LINK, p.getX() + Math.cos(round + i * Math.PI) * 0.75, p.getY() + high, p.getZ() + Math.sin(round + i * Math.PI) * 0.75, 1, 0.02, 0.05, 0.02, 0.02);
            return;
        }
        HAULS.remove(p.getUUID());
        ItemStack chain = worn(p);
        if (chain.isEmpty() || !h.to.equals(staple(chain))) return;
        haul(p.level(), p, h.to);
        for (int i = 0; i < Relics.places(p).size(); i++)
            if (Relics.places(p).get(i).is(Relics.GOLDEN_CHAIN.get())) {
                ItemStack spent = Relics.places(p).get(i).copy();
                staple(spent, null, 0);
                Relics.put(p, i, spent);
            }
    }

    static ItemStack worn(ServerPlayer p) {
        for (ItemStack s : Relics.places(p)) if (s.is(Relics.GOLDEN_CHAIN.get())) return s;
        return ItemStack.EMPTY;
    }

    /** Straight up to the staple, with whatever stands near; every veil passed costs what climbing it would, all at once. */
    public static void haul(ServerLevel level, ServerPlayer p, BlockPos to) {
        int from = floor(slabOf(p.position())), up = floor(slabOf(Vec3.atCenterOf(to)));
        List<Entity> with = level.getEntities(p, p.getBoundingBox().inflate(WITH), e -> e.isAlive() && !e.isSpectator() && e.getVehicle() == null && (!(e instanceof Player o) || o.isShiftKeyDown()));
        Vec3 dest = Vec3.atBottomCenterOf(to.above());
        Vec3 mine = p.position();
        p.teleportTo(level, dest.x, dest.y, dest.z, java.util.Set.<Relative>of(), p.getYRot(), p.getXRot(), true);
        for (Entity e : with) {
            Vec3 off = e.position().subtract(mine);
            e.teleportTo(level, dest.x + off.x, dest.y + Math.max(0, off.y), dest.z + off.z, java.util.Set.<Relative>of(), e.getYRot(), e.getXRot(), true);
        }
        level.playSound(null, to, SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 1.4f, 0.6f);
        for (int floor = from; floor > up; floor--) {
            if (!p.isCreative()) AbyssRules.charge(p, slab(floor));
            for (Entity e : with) if (e instanceof ServerPlayer o && !o.isCreative()) AbyssRules.charge(o, slab(floor));
        }
    }

    /** For tests. */
    public static void stapled(ItemStack s, BlockPos at) {
        staple(s, at, slabOf(Vec3.atCenterOf(at)));
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        HAULS.clear();
    }
}
