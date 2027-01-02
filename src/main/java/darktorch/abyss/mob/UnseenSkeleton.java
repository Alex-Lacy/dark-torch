package darktorch.abyss.mob;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssWeather;
import darktorch.abyss.Slabs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The skeleton in the rain. There is nothing of it to see but its bow, the rain breaking on its skull and shoulders, and every arrow that has
 * hit it, which stay: the more it's shot, the better it's seen. Out of the rain its bones clack before it shoots.
 */
public class UnseenSkeleton extends Skeleton {
    private static final EntityDataAccessor<Boolean> WET = SynchedEntityData.defineId(UnseenSkeleton.class, EntityDataSerializers.BOOLEAN);
    /** Rain breaking on something: paler than rain in a puddle. */
    private static final DustParticleOptions SPRAY = new DustParticleOptions(0xC4E2F0, 0.35f);
    private boolean drew;

    public UnseenSkeleton(EntityType<? extends Skeleton> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WET, false);
    }

    /** Whether rain is falling on it. */
    public boolean wet() {
        return entityData.get(WET);
    }

    @Override
    public boolean isInvisible() {
        return true;
    }

    /** Whether rain of any sort comes down on a place, with nothing over it. */
    static boolean rained(ServerLevel level, BlockPos at) {
        if (level.dimension() != Abyss.LEVEL) return level.isRainingAt(at.above());
        if (Slabs.slabAt(at.getX(), at.getZ()) != AbyssMap.CHESED) return false;
        Vec3 v = Slabs.virtual(Vec3.atBottomCenterOf(at));
        AbyssWeather.Rain rain = AbyssWeather.on(AbyssLight.map(level), level.getGameTime(), v.x, at.getY() + 1, v.z);
        if (rain != AbyssWeather.Rain.DRIZZLE && rain != AbyssWeather.Rain.DOWNPOUR) return false;
        for (int k = 2; k < 14; k++) if (level.getBlockState(at.above(k)).isSolid()) return false;
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level) {
            if (tickCount % 10 == 1) entityData.set(WET, rained(level, blockPosition()));
            // Nothing that hits it falls out again.
            removeArrowTime = 600;
            if (isUsingItem() && !drew) {
                // The bow is heard every time.
                playSound(SoundEvents.CROSSBOW_LOADING_START.value(), 1.2f, 0.8f);
                if (!wet()) playSound(SoundEvents.SKELETON_AMBIENT, 1.4f, 1.5f);
            }
            drew = isUsingItem();
        } else if (wet() && isAlive()) {
            for (int i = 0; i < 2; i++) {
                boolean head = random.nextInt(3) > 0;
                double a = yBodyRot * Mth.DEG_TO_RAD, out = head ? 0 : random.nextBoolean() ? 0.34 : -0.34;
                level().addParticle(SPRAY, getX() + Math.cos(a) * out + (random.nextDouble() - 0.5) * 0.4, getY() + (head ? 1.98 : 1.48), getZ() + Math.sin(a) * out + (random.nextDouble() - 0.5) * 0.4, (random.nextDouble() - 0.5) * 0.3, 0.2, (random.nextDouble() - 0.5) * 0.3);
            }
            if (onGround() && walkAnimation.speed() > 0.2f && tickCount % 5 == 0) level().addParticle(ParticleTypes.SPLASH, getX(), getY() + 0.05, getZ(), 0, 0.1, 0);
        }
    }

    /** It comes closer than other archers before it shoots: to be shot from far off by nothing isn't fair. */
    @Override
    public void reassessWeaponGoal() {
        super.reassessWeaponGoal();
        if (level() instanceof ServerLevel && goalSelector.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof RangedBowAttackGoal<?>)) {
            goalSelector.removeAllGoals(g -> g instanceof RangedBowAttackGoal<?>);
            goalSelector.addGoal(4, new RangedBowAttackGoal<>(this, 1, level().getDifficulty() == Difficulty.HARD ? 30 : 40, 10));
        }
    }

    /** Only a bow: a helmet walking about by itself is another joke. */
    @Override
    protected void populateDefaultEquipmentSlots(RandomSource r, DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
    }

    /** The cold doesn't make a stray of it. */
    @Override
    public boolean canFreeze() {
        return false;
    }
}
