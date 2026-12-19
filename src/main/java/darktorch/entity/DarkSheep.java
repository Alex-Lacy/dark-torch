package darktorch.entity;

import darktorch.ModBlocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/**
 * A sheep of its own kind: black wool that sheds dark wool, a pool of shadow round it like a walking
 * dark torch, and it breeds only with its own kind (Animal.canMate wants the same class), so dark wool
 * stays scarce. Can't be dyed.
 */
public class DarkSheep extends Sheep {
    public DarkSheep(EntityType<? extends Sheep> type, Level level) {
        super(type, level);
    }

    /** The creeper this sheep spawns: dark sheep make dark creepers, abyssal sheep abyssal ones. */
    protected EntityType<? extends DarkCreeper> creeper() {
        return darktorch.ModEntities.DARK_CREEPER.get();
    }

    /** Ticks to the next spawn try (-1 until first set). */
    private int spawnDelay = -1;

    /** Radius checked for creepers of its kind against the cap, and the reach of a spawn spot. */
    public static final int CAP_RADIUS = 8, SPAWN_REACH = 4, SPAWN_TRIES = 6, MAX_BLOCK_LIGHT = 7;

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel server && isAlive()) spawnerTick(server);
    }

    private int nextDelay() {
        int min = darktorch.ModConfigs.SHEEP_SPAWNER_MIN_DELAY.getAsInt();
        int max = Math.max(min, darktorch.ModConfigs.SHEEP_SPAWNER_MAX_DELAY.getAsInt());
        return min + getRandom().nextInt(max - min + 1);
    }

    /** Like a small spawner: every 20-35 s, with a player near and not on peaceful, one creeper of its kind. */
    private void spawnerTick(ServerLevel level) {
        if (spawnDelay < 0) spawnDelay = nextDelay();
        if (--spawnDelay > 0) return;
        spawnDelay = nextDelay();
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        double range = darktorch.ModConfigs.SHEEP_SPAWNER_PLAYER_RANGE.getAsInt();
        boolean near = false;
        for (var p : level.players()) {
            if (!p.isSpectator() && p.distanceToSqr(this) <= range * range) {
                near = true;
                break;
            }
        }
        if (near) trySpawn(level);
    }

    /** How many creepers of this sheep's kind are within {@link #CAP_RADIUS} blocks. */
    public int creepersNear(ServerLevel level) {
        EntityType<?> type = creeper();
        return level.getEntitiesOfClass(DarkCreeper.class, getBoundingBox().inflate(CAP_RADIUS), c -> c.getType() == type).size();
    }

    /** The creepers this sheep spawned (saved with it); dead, despawned and unloaded ones are dropped as they're found. */
    private final java.util.List<java.util.UUID> offspring = new java.util.ArrayList<>();

    /** How many of this sheep's creepers are alive and loaded, wherever they wandered. */
    public int livingOffspring(ServerLevel level) {
        offspring.removeIf(id -> {
            var e = level.getEntity(id);
            return e == null || !e.isAlive();
        });
        return offspring.size();
    }

    /** Sheep-spawned creepers of this sheep's kind within a radius (natural ones of the kind don't count). */
    public int sheepCreepersNear(ServerLevel level, int radius) {
        EntityType<?> type = creeper();
        double r2 = (double) radius * radius;
        return level.getEntitiesOfClass(DarkCreeper.class, getBoundingBox().inflate(radius),
                c -> c.getType() == type && c.fromSheep() && c.distanceToSqr(this) <= r2).size();
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (!offspring.isEmpty()) out.store("DarktorchOffspring", net.minecraft.core.UUIDUtil.CODEC.listOf(), java.util.List.copyOf(offspring));
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        offspring.clear();
        in.read("DarktorchOffspring", net.minecraft.core.UUIDUtil.CODEC.listOf()).ifPresent(offspring::addAll);
    }

    /**
     * One spawn try (the timer, player and difficulty gates aside): up to {@link #SPAWN_TRIES} random spots
     * within 4 blocks across and 1 up or down. A spot needs room for the creeper, something with a top
     * to stand on (glass, slabs, leaves and fences count: no full-block rule) and block light, after
     * darkness, of 7 or less. Sky light never counts. Returns the creeper spawned, or null.
     */
    public DarkCreeper trySpawn(ServerLevel level) {
        int cap = darktorch.ModConfigs.SHEEP_SPAWNER_MAX_NEARBY.getAsInt();
        if (creepersNear(level) >= cap) return null;
        if (livingOffspring(level) >= darktorch.ModConfigs.SHEEP_SPAWNER_MAX_OFFSPRING.getAsInt()) return null;
        if (sheepCreepersNear(level, darktorch.ModConfigs.SHEEP_SPAWNER_AREA_RADIUS.getAsInt()) >= darktorch.ModConfigs.SHEEP_SPAWNER_AREA_CAP.getAsInt()) return null;
        var random = getRandom();
        net.minecraft.core.BlockPos base = blockPosition();
        for (int i = 0; i < SPAWN_TRIES; i++) {
            net.minecraft.core.BlockPos p = base.offset(random.nextInt(2 * SPAWN_REACH + 1) - SPAWN_REACH,
                    random.nextInt(3) - 1, random.nextInt(2 * SPAWN_REACH + 1) - SPAWN_REACH);
            net.minecraft.core.BlockPos below = p.below();
            if (level.getBlockState(below).getCollisionShape(level, below).isEmpty()) continue;
            if (!level.getFluidState(p).isEmpty()) continue;
            if (level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, p) > MAX_BLOCK_LIGHT) continue;
            DarkCreeper c = creeper().create(level, EntitySpawnReason.SPAWNER);
            if (c == null) return null;
            c.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            c.setYRot(random.nextFloat() * 360f);
            if (!level.noCollision(c)) continue;
            c.setFromSheep(true);
            level.addFreshEntity(c);
            offspring.add(c.getUUID());
            return c;
        }
        return null;
    }

    protected ItemLike wool() {
        return ModBlocks.DARK_WOOL.get();
    }

    @Override
    public DyeColor getColor() {
        return DyeColor.BLACK;
    }

    @Override
    public void setColor(DyeColor color) {
        super.setColor(DyeColor.BLACK);
    }

    @Override
    public Sheep getBreedOffspring(ServerLevel level, AgeableMob mate) {
        return (Sheep) getType().create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public void shear(ServerLevel level, SoundSource source, ItemStack tool) {
        level.playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0f, 0.8f);
        setSheared(true);
        int n = 1 + getRandom().nextInt(3);
        for (int i = 0; i < n; i++) spawnAtLocation(level, new ItemStack(wool()));
    }
}
