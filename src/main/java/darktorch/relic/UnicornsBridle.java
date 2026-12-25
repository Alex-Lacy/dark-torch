package darktorch.relic;

import darktorch.abyss.mob.ChesedBeasts;
import darktorch.abyss.mob.Unicorn;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Unicorn's Bridle (relics/build-entries/05-chesed.md): use it on open ground and your Unicorn comes; use it again and it
 * goes. Ridden, it gallops on empty air for 4 seconds, then needs 2 on the ground; out of air it falls slowly. Lightning never
 * strikes it or its rider, and oil and shock don't stop it. If it dies it can't be called for an hour. Kill a Unicorn while you own
 * the Bridle and the Bridle falls apart. Given by a Unicorn fed 5 blue lotus by someone who has never killed one (Unicorn.java).
 */
public final class UnicornsBridle extends RelicItem {
    public UnicornsBridle(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    /** An hour, real time, after it dies; how near it must be to be sent away rather than called to you. */
    public static final int REST = 72_000;
    static final double SENDS = 48;
    private static final String BOND = "Bond", PACKED = "Unicorn", RESTS = "darktorch_bridle_rest";

    @Override
    public InteractionResult use(Level level, Player p, InteractionHand hand) {
        if (!(level instanceof ServerLevel l)) return InteractionResult.SUCCESS;
        return call(l, p, p.getItemInHand(hand), true) ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
    }

    static CompoundTag data(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d == null ? new CompoundTag() : d.copyTag();
    }

    public static @Nullable UUID bond(ItemStack s) {
        return data(s).read(BOND, UUIDUtil.CODEC).orElse(null);
    }

    /** The tamed one that gave it is the one it calls. */
    public static void bind(ItemStack bridle, Unicorn u) {
        UUID b = UUID.randomUUID();
        CompoundTag t = data(bridle);
        t.store(BOND, UUIDUtil.CODEC, b);
        bridle.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        u.bond = b;
    }

    public static @Nullable Unicorn out(ServerLevel level, @Nullable UUID bond) {
        if (bond == null) return null;
        for (Unicorn u : level.getEntities(ChesedBeasts.UNICORN.get(), u -> bond.equals(u.bond) && u.isAlive())) return u;
        return null;
    }

    private static CompoundTag kept(Player p) {
        return p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
    }

    public static long restsUntil(Player p) {
        return kept(p).getLongOr(RESTS, 0);
    }

    /** {@code room}: whether to ask for room first. Returns whether anything happened. */
    public static boolean call(ServerLevel level, Player p, ItemStack bridle, boolean room) {
        UUID bond = bond(bridle);
        Unicorn u = out(level, bond);
        if (u != null && u.distanceTo(p) <= SENDS) {
            // It goes, and the bridle keeps it as it was.
            u.ejectPassengers();
            var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
            u.saveWithoutId(out);
            CompoundTag t = data(bridle);
            t.put(PACKED, out.buildResult());
            bridle.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, u.getX(), u.getY() + 1, u.getZ(), 20, 0.5, 0.8, 0.5, 0.05);
            level.playSound(null, u.blockPosition(), SoundEvents.HORSE_BREATHE, SoundSource.NEUTRAL, 1, 0.6f);
            u.discard();
            return true;
        }
        if (level.getGameTime() < restsUntil(p)) {
            long mins = (restsUntil(p) - level.getGameTime()) / 1200 + 1;
            p.sendOverlayMessage(Component.translatable("item.darktorch.unicorns_bridle.rests", mins));
            return false;
        }
        if (room && !p.onGround()) return false;
        Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot()).scale(2.2), at = p.position().add(ahead);
        if (!level.mayInteract(p, net.minecraft.core.BlockPos.containing(at))) return false;
        if (u != null) {
            // Far off: it comes.
            u.ejectPassengers();
            u.snapTo(at.x, p.getY(), at.z, p.getYRot() + 180, 0);
            u.called(p, bond);
            return true;
        }
        Unicorn fresh = ChesedBeasts.UNICORN.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (fresh == null) return false;
        CompoundTag t = data(bridle);
        if (t.get(PACKED) instanceof CompoundTag packed) fresh.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), packed));
        if (bond == null) {
            bond = UUID.randomUUID();
            t.store(BOND, UUIDUtil.CODEC, bond);
        }
        fresh.snapTo(at.x, p.getY(), at.z, p.getYRot() + 180, 0);
        if (room && !level.noCollision(fresh, fresh.getBoundingBox().deflate(0.05))) return false;
        fresh.called(p, bond);
        fresh.setHealth(Math.max(fresh.getHealth(), 1));
        t.remove(PACKED);
        bridle.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        level.addFreshEntity(fresh);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, at.x, p.getY() + 1, at.z, 20, 0.5, 0.8, 0.5, 0.05);
        level.playSound(null, fresh.blockPosition(), SoundEvents.HORSE_AMBIENT, SoundSource.NEUTRAL, 1, 0.7f);
        return true;
    }

    /** It died: whoever it carried waits an hour to call another. */
    public static void died(ServerLevel level, Unicorn u) {
        if (u.rider != null && level.getServer().getPlayerList().getPlayer(u.rider) instanceof ServerPlayer p) rest(p, level.getGameTime());
    }

    public static void rest(Player p, long now) {
        CompoundTag kept = kept(p);
        kept.putLong(RESTS, now + REST);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
    }

    /** They killed one, with the Bridle on them: it falls apart, and goes back to the pool. */
    public static void fallsApart(ServerLevel level, ServerPlayer p) {
        boolean lost = false;
        for (ItemStack s : p.getInventory()) if (s.is(Relics.UNICORNS_BRIDLE.get())) {
            s.setCount(0);
            lost = true;
        }
        if (!lost) return;
        RelicRegister.of(level).lost(Relics.UNICORNS_BRIDLE.get());
        p.sendOverlayMessage(Component.translatable("item.darktorch.unicorns_bridle.falls"));
        level.playSound(null, p.blockPosition(), SoundEvents.LEAD_BREAK, SoundSource.PLAYERS, 1, 0.8f);
    }

    /** Lightning never strikes it, or whoever's on it. */
    static void struck(EntityStruckByLightningEvent event) {
        if (event.getEntity().getVehicle() instanceof Unicorn) event.setCanceled(true);
    }
}
