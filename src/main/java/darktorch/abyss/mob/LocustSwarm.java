package darktorch.abyss.mob;

import darktorch.abyss.AbyssRules;
import darktorch.abyss.Netzach;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** The eighth plague. A cloud that crosses the garden in a straight line, and eats what it passes over. */
public class LocustSwarm extends Entity {
    /** How far out it reaches, how far up and down, how fast it goes, and how far off it starts. */
    public static final double WIDE = 26, HIGH = 15, SPEED = 0.32, FROM = 130;
    private static final int LASTS = (int) (FROM * 2.4 / SPEED);

    public LocustSwarm(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** Sends one over somebody. */
    public static void send(ServerLevel level, ServerPlayer p) {
        LocustSwarm s = new LocustSwarm(NetzachMobs.SWARM.get(), level);
        double a = level.getRandom().nextDouble() * Math.PI * 2;
        s.setPos(p.getX() - Math.cos(a) * FROM, p.getY() + 3, p.getZ() - Math.sin(a) * FROM);
        s.setDeltaMovement(Math.cos(a) * SPEED, 0, Math.sin(a) * SPEED);
        level.addFreshEntity(s);
    }

    /** How deep in it a point is, 0 to 1. */
    public double in(Vec3 p, Vec3 at) {
        double x = (p.x - at.x) / WIDE, y = (p.y - at.y) / HIGH, z = (p.z - at.z) / WIDE;
        return Math.clamp((1 - Math.sqrt(x * x + y * y + z * z)) * 4, 0, 1);
    }

    @Override
    public void tick() {
        super.tick();
        setPos(position().add(getDeltaMovement()));
        if (!(level() instanceof ServerLevel level)) return;
        if (tickCount > LASTS) {
            discard();
            return;
        }
        if (tickCount % 20 == 0) for (ServerPlayer p : level.players()) {
            double d = p.position().distanceTo(position());
            // The drone of it gets there long before it does.
            if (d < FROM) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BEE_LOOP_AGGRESSIVE), SoundSource.HOSTILE,
                    p.getX() + (getX() - p.getX()) * 0.1, p.getY(), p.getZ() + (getZ() - p.getZ()) * 0.1, (float) Math.clamp(1.4 - d / FROM, 0.15, 1.4), 0.5f, level.getRandom().nextLong()));
        }
        if (tickCount % 10 != 0) return;
        for (ServerPlayer p : level.players()) if (AbyssRules.canHurt(p) && in(p.getEyePosition(), position()) > 0 && !sheltered(level, p)) {
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0, false, false, true));
            Netzach.ground(p);
            if (tickCount % 40 == 0) eat(level, p);
        }
        Netzach.swept(level, this);
    }

    /** Under a roof, or by a fire. */
    public static boolean sheltered(ServerLevel level, ServerPlayer p) {
        BlockPos at = BlockPos.containing(p.getEyePosition());
        for (int k = 1; k <= 8; k++) if (!level.getBlockState(at.above(k)).getCollisionShape(level, at.above(k)).isEmpty()) return true;
        for (BlockPos b : BlockPos.betweenClosed(at.offset(-4, -3, -4), at.offset(4, 2, 4))) {
            BlockState s = level.getBlockState(b);
            if (s.is(BlockTags.FIRE) || CampfireBlock.isLitCampfire(s)) return true;
        }
        return Netzach.bower(level, p.position()) != null;
    }

    private static void eat(ServerLevel level, ServerPlayer p) {
        var pack = p.getInventory();
        int from = level.getRandom().nextInt(36);
        for (int k = 0; k < 36; k++) {
            ItemStack s = pack.getItem((from + k) % 36);
            if (!s.has(DataComponents.FOOD) || s.is(darktorch.abyss.AbyssBlocks.POMEGRANATE.get())) continue;
            s.shrink(1);
            level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EAT.value(), SoundSource.HOSTILE, 0.8f, 1.6f);
            return;
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}
}
