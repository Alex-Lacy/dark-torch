package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Three more of Hod's relics (relics/build-entries/09-hod.md): the Sidearm, the Winged Sandals and the Poisoner.
 * Provisional, for AL's review.
 */
public final class HodArms {
    private HodArms() {}

    // ---- The Sidearm ----

    public static final int ROUNDS = 6, BETWEEN = 10, RELOAD = 4 * 20;
    public static final double RANGE = 40, FULL_TO = 20, HEARD = 64;
    static final float HARM = 6, HARM_AT_RANGE = 2;
    private static final String RELOADED_AT = "darktorch_sidearm_reloaded";

    public static final class Sidearm extends RelicItem {
        public Sidearm(Properties properties) {
            super(properties, Grade.YETZIRAH, true);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            // The gun does its own moving, so the arm doesn't swing.
            if (!(player instanceof ServerPlayer p)) return InteractionResult.CONSUME;
            ItemStack gun = p.getItemInHand(hand);
            if (p.isShiftKeyDown() || rounds(gun) == 0) return reload(p, gun) ? InteractionResult.CONSUME : InteractionResult.FAIL;
            return fire(p, gun) != null || rounds(gun) >= 0 ? InteractionResult.CONSUME : InteractionResult.FAIL;
        }

        /** A round fewer in it is no reason to put it away and take it out again. */
        @Override
        public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
            return slotChanged || !before.is(after.getItem());
        }

        @Override
        public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, net.minecraft.world.entity.EquipmentSlot slot) {
            if (!(holder instanceof Player p)) return;
            long done = p.getPersistentData().getLongOr(RELOADED_AT, 0);
            if (done != 0 && level.getGameTime() >= done) {
                p.getPersistentData().remove(RELOADED_AT);
                stack.set(Relics.ROUNDS.get(), ROUNDS);
                stack.remove(Relics.RESTS_UNTIL.get());
                level.playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
            }
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> out, net.minecraft.world.item.TooltipFlag flag) {
            super.appendHoverText(stack, context, display, out, flag);
            out.accept(net.minecraft.network.chat.Component.translatable("item.darktorch.sidearm.loaded", rounds(stack)).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    public static int rounds(ItemStack gun) {
        return gun.getOrDefault(Relics.ROUNDS.get(), ROUNDS);
    }

    public static boolean reloading(Player p) {
        return p.getPersistentData().contains(RELOADED_AT);
    }

    public static boolean reload(ServerPlayer p, ItemStack gun) {
        if (reloading(p) || rounds(gun) == ROUNDS) return false;
        p.getPersistentData().putLong(RELOADED_AT, p.level().getGameTime() + RELOAD);
        // For the eye: the cylinder swings out and is filled by then.
        gun.set(Relics.RESTS_UNTIL.get(), p.level().getGameTime() + RELOAD);
        p.level().playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_LOADING_START.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
        return true;
    }

    /** Struck where you point the moment you fire. Returns what it hit, or null. Everything within 64 blocks hears it. */
    public static LivingEntity fire(ServerPlayer p, ItemStack gun) {
        return fire(p, gun, true);
    }

    /** {@code heard}: whether the mobs round about come; game tests fire quietly, so as not to call other tests' mobs. */
    public static LivingEntity fire(ServerPlayer p, ItemStack gun, boolean heard) {
        ServerLevel level = p.level();
        if (reloading(p) || rounds(gun) <= 0 || p.getCooldowns().isOnCooldown(gun) || !ClerksCrown.mayShoot(p)) return null;
        gun.set(Relics.ROUNDS.get(), rounds(gun) - 1);
        p.getCooldowns().addCooldown(gun, BETWEEN);
        GevurahRelics.loud(level, p.position());
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1), end = eye.add(look.scale(RANGE));
        HitResult wall = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();
        LivingEntity target = null;
        Vec3 at = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(eye, end).inflate(1), e -> e != p && e.isAlive() && !e.isSpectator())) {
            var through = e.getBoundingBox().inflate(0.3).clip(eye, end);
            if (through.isEmpty()) continue;
            double d = eye.distanceToSqr(through.get());
            if (d < best) {
                best = d;
                target = e;
                at = through.get();
            }
        }
        level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.5f, 2f);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, eye.x + look.x, eye.y + look.y - 0.1, eye.z + look.z, 4, 0.05, 0.05, 0.05, 0.01);
        RelicShow.at(level, RelicShow.Kind.SHOT, eye.add(look.scale(0.8)).add(look.cross(new Vec3(0, 1, 0)).normalize().scale(0.3)).add(0, -0.25, 0), at == null ? end : at, 30);
        if (heard) for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(HEARD), m -> m instanceof Enemy && m.getTarget() == null && m.distanceToSqr(p) < HEARD * HEARD))
            m.getNavigation().moveTo(p.getX(), p.getY(), p.getZ(), 1.0);
        if (target == null) return null;
        double d = eye.distanceTo(at);
        float harm = d <= FULL_TO ? HARM : (float) (HARM - (HARM - HARM_AT_RANGE) * (d - FULL_TO) / (RANGE - FULL_TO));
        target.hurtServer(level, p.damageSources().playerAttack(p), harm);
        return target;
    }

    // ---- The Winged Sandals ----

    /** Eight steps of air, all back the moment you touch anything solid. */
    public static final int STEPS = 8;
    static final double STEP_UP = 0.62, STEP_ON = 0.55;
    private static final String STEPS_LEFT = "darktorch_winged_sandals";
    /** The key the client sends for a jump in mid-air: past the relic keys and their held forms. */
    public static final int AIR_STEP = 99;

    public static int steps(Player p) {
        return p.getPersistentData().getIntOr(STEPS_LEFT, STEPS);
    }

    /** Every tick: touching floor, wall or ceiling gives all eight back. */
    static void sandals(ServerPlayer p) {
        if (steps(p) < STEPS && (p.onGround() || p.horizontalCollision || p.verticalCollision)) p.getPersistentData().remove(STEPS_LEFT);
    }

    /** Spring off nothing, up to 4 blocks the way you're moving. Each step clears your fall so far. */
    public static boolean airStep(ServerPlayer p) {
        if (!Relics.isWorn(p, Relics.WINGED_SANDALS.get()) || p.onGround() || p.getAbilities().flying || p.isPassenger() || steps(p) <= 0) return false;
        p.getPersistentData().putInt(STEPS_LEFT, steps(p) - 1);
        Vec3 v = p.getDeltaMovement(), flat = new Vec3(v.x, 0, v.z);
        if (flat.lengthSqr() < 1e-4) flat = Vec3.directionFromRotation(0, p.getYRot());
        flat = flat.normalize().scale(STEP_ON);
        p.setDeltaMovement(flat.x, STEP_UP, flat.z);
        p.needsSync = true;
        p.resetFallDistance();
        p.level().playSound(null, p.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.5f, 1.8f);
        RelicShow.at((ServerLevel) p.level(), RelicShow.Kind.STEP, p.position(), 12);
        return true;
    }

    // ---- The Poisoner ----

    public static final int POISONS = 15 * 20, POISONS_EVERY = 2 * 60 * 20;
    public static final double POISONS_WITHIN = 16;
    private static final String POISONER_READY = "darktorch_poisoner_ready";
    /** Who has it going, and until when. */
    private static final List<Object[]> POISONING = new ArrayList<>();

    public static final class Poisoner extends RelicItem implements RelicItem.Power {
        public Poisoner(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        @Override
        public boolean power(ServerPlayer p, ItemStack stack) {
            return poison(p);
        }
    }

    /** For 15 seconds, within 16 blocks, whatever would heal hurts instead. You too. */
    public static boolean poison(ServerPlayer p) {
        long now = p.level().getGameTime();
        if (now < p.getPersistentData().getLongOr(POISONER_READY, 0)) return false;
        p.getPersistentData().putLong(POISONER_READY, now + POISONS_EVERY);
        POISONING.add(new Object[] {p.getUUID(), now + POISONS});
        p.level().playSound(null, p.blockPosition(), SoundEvents.WITCH_DRINK, SoundSource.PLAYERS, 1f, 0.6f);
        RelicShow.on(p, RelicShow.Kind.POISON, POISONS);
        RelicShow.works(p, Relics.POISONER.get(), POISONS);
        return true;
    }

    /** Whether healing on this is turned to harm. */
    public static boolean poisoned(LivingEntity e) {
        if (POISONING.isEmpty() || !(e.level() instanceof ServerLevel level)) return false;
        long now = level.getGameTime();
        POISONING.removeIf(o -> (long) o[1] <= now);
        for (Object[] o : POISONING) {
            var by = level.getPlayerByUUID((UUID) o[0]);
            if (by != null && by.level() == e.level() && by.distanceToSqr(e) <= POISONS_WITHIN * POISONS_WITHIN) return true;
        }
        return false;
    }

    /** Every heart that would be restored is taken instead. It can't take a boss's last half heart. */
    static void healingHurts(net.neoforged.neoforge.event.entity.living.LivingHealEvent event) {
        LivingEntity e = event.getEntity();
        if (event.getAmount() <= 0 || !poisoned(e)) return;
        float harm = event.getAmount();
        event.setCanceled(true);
        if (ClarentItem.great(e)) harm = Math.min(harm, e.getHealth() - 1);
        if (harm <= 0) return;
        e.hurtServer((ServerLevel) e.level(), e.damageSources().magic(), harm);
    }

    public static void forgetAll() {
        POISONING.clear();
    }
}
