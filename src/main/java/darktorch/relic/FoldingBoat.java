package darktorch.relic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Folding Boat (relics/build-entries/10-yesod.md), the engineer's first half: shaken out, a boat for four with a chest
 * in the bow. It sails on any liquid, water and lava alike, never burns, and off an edge it glides down like a leaf,
 * turning slowly. It never rises out of what it sails on. Sneak and use it, empty and with nobody aboard, to fold it up.
 * Mist and the tops of clouds wait for the second half. Provisional, for AL's review.
 */
public final class FoldingBoat extends ChestBoat {
    public static final int SEATS = 4;
    /** The leaf's fall: no faster than this, turning this much a tick. */
    static final double GLIDE = -0.08;
    static final float TURNS = 1.5f;

    public FoldingBoat(EntityType<? extends ChestBoat> type, Level level) {
        super(type, level, () -> Relics.FOLDING_BOAT.get());
    }

    @Override
    public boolean canBoatInFluid(FluidState state) {
        return !state.isEmpty();
    }

    @Override
    public boolean canBoatInFluid(net.neoforged.neoforge.fluids.FluidType type) {
        return !type.isAir();
    }

    @Override
    protected int getMaxPassengers() {
        return SEATS;
    }

    /** Two by two along the hull, the chest in the bow ahead of them. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        int i = Math.max(0, getPassengers().indexOf(passenger));
        double along = i < 2 ? 0.1 : -0.7, across = i % 2 == 0 ? 0.35 : -0.35;
        if (getPassengers().size() == 1) across = 0;
        return new Vec3(across, rideHeight(dimensions), along).yRot(-getYRot() * (float) (Math.PI / 180.0));
    }

    @Override
    public void tick() {
        super.tick();
        boolean afloat = getFluidHeight(net.minecraft.tags.FluidTags.WATER) > 0 || getFluidHeight(net.minecraft.tags.FluidTags.LAVA) > 0 || isInLiquid();
        if (!onGround() && !afloat) {
            Vec3 v = getDeltaMovement();
            if (v.y < GLIDE) setDeltaMovement(v.x, GLIDE, v.z);
            if (!getPassengers().isEmpty()) setYRot(getYRot() + TURNS);
            fallDistance = 0;
        } else if (!afloat) {
            Vec3 v = getDeltaMovement();
            if (v.y > 0) setDeltaMovement(v.x, 0, v.z);
        }
        if (isOnFire()) clearFire();
    }

    /** Folded: only empty, with nobody and nothing aboard. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (player.isSecondaryUseActive() && player.getItemInHand(hand).isEmpty()) {
            if (!getPassengers().isEmpty() || !isChestVehicleEmpty()) return InteractionResult.FAIL;
            if (level() instanceof ServerLevel) {
                discard();
                ItemStack folded = RelicRegister.of((ServerLevel) level()).again(Relics.FOLDING_BOAT.get());
                if (!player.getInventory().add(folded)) spawnAtLocation((ServerLevel) level(), folded);
                level().playSound(null, blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1f, 0.8f);
            }
            return InteractionResult.SUCCESS;
        }
        return super.interact(player, hand, location);
    }

    public static final class Folded extends RelicItem {
        public Folded(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        /** Shaken out where you look, on water, lava or land, as a boat is set down. */
        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
            if (hit.getType() != HitResult.Type.BLOCK) return InteractionResult.PASS;
            if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
            return shakeOut(server, player, hit.getLocation(), player.getItemInHand(hand)) != null ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
        }
    }

    public static FoldingBoat shakeOut(ServerLevel level, Player by, Vec3 at, ItemStack folded) {
        FoldingBoat boat = darktorch.abyss.mob.NetzachMobs.FOLDING_BOAT.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (boat == null) return null;
        boat.setInitialPos(at.x, at.y, at.z);
        boat.setYRot(by.getYRot());
        if (!level.noCollision(boat, boat.getBoundingBox())) return null;
        level.addFreshEntity(boat);
        folded.consume(1, by);
        level.playSound(null, boat.blockPosition(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1f, 0.6f);
        return boat;
    }
}
