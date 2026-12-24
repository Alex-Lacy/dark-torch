package darktorch.abyss.mob;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Where the Doorkeeper comes through. Either a door that was there already, and this is only the light falling out of it,
 * or one it draws for itself, in a wall or in the open sky. It faces the way it opens.
 */
public class LightDoor extends Entity {
    private static final EntityDataAccessor<Boolean> REAL = SynchedEntityData.defineId(LightDoor.class, EntityDataSerializers.BOOLEAN), ALOFT = SynchedEntityData.defineId(LightDoor.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LASTS = SynchedEntityData.defineId(LightDoor.class, EntityDataSerializers.INT);
    /** How long it takes to swing open, or shut. */
    public static final int SWING = 9;
    private @Nullable BlockPos door;

    public LightDoor(EntityType<? extends LightDoor> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Opens it. {@code door} is the lower half of the real one, or null. */
    static LightDoor open(ServerLevel level, Doorkeeper.Way way, int lasts) {
        LightDoor d = new LightDoor(TiferetMobs.LIGHT_DOOR.get(), level);
        d.setPos(way.at());
        d.setYRot((float) Math.toDegrees(Math.atan2(-way.out().x, way.out().z)));
        d.door = way.door();
        d.entityData.set(REAL, way.door() != null);
        d.entityData.set(ALOFT, way.aloft());
        d.entityData.set(LASTS, lasts);
        level.addFreshEntity(d);
        level.playSound(null, d.getX(), d.getY() + 1, d.getZ(), Voices.KEEPER_LATCH.get(), SoundSource.HOSTILE, 1.8f, 0.7f);
        level.playSound(null, d.getX(), d.getY() + 1, d.getZ(), Voices.KEEPER_HINGE.get(), SoundSource.HOSTILE, 1.4f, 0.55f);
        d.swing(true);
        return d;
    }

    public boolean real() {
        return entityData.get(REAL);
    }

    public boolean aloft() {
        return entityData.get(ALOFT);
    }

    public int lasts() {
        return entityData.get(LASTS);
    }

    /** Whether somebody has shut the door it was coming through. */
    boolean shut() {
        if (door == null) return false;
        BlockState s = level().getBlockState(door);
        return !(s.getBlock() instanceof DoorBlock) || !s.getValue(DoorBlock.OPEN);
    }

    @Nullable BlockPos door() {
        return door;
    }

    void swing(boolean open) {
        if (door == null) return;
        BlockState s = level().getBlockState(door);
        if (s.getBlock() instanceof DoorBlock b && s.getValue(DoorBlock.OPEN) != open) b.setOpen(null, level(), s, door, open);
    }

    void last(int more) {
        entityData.set(LASTS, tickCount + more);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || tickCount < lasts()) return;
        swing(false);
        discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(REAL, false);
        builder.define(ALOFT, false);
        builder.define(LASTS, 80);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}
}
