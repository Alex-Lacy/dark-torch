package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.Vec3;

/**
 * The Beak (relics/build-entries/09-hod.md): a plague doctor's mask. You breathe safely in any gas or cloud, and it keeps
 * one breath of the last, to breathe back out in a cone 8 blocks long. Provisional, for AL's review.
 */
public final class Beak extends RelicItem implements RelicItem.Power {
    public static final double CONE = 8, CONE_COS = Math.cos(Math.toRadians(30));
    /** A new cloud replaces the old only when you sneak in it for a second. */
    public static final int SNEAK_IN = 20;
    private static final String SNEAKING = "darktorch_beak_sneaking";
    /** The Poison Cylinder's gas, kept as a breath: what it does to a mob, as near as a potion can say it. */
    static final PotionContents CYLINDER_GAS = new PotionContents(java.util.Optional.empty(), java.util.Optional.of(0xD8D040), List.of(new MobEffectInstance(MobEffects.POISON, 200, 2)), java.util.Optional.empty());

    public Beak(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    public static PotionContents breath(ItemStack stack) {
        return stack.getOrDefault(Relics.BREATH.get(), PotionContents.EMPTY);
    }

    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        if (!breath(stack).hasEffects()) return false;
        exhale(p, breath(stack));
        stack.remove(Relics.BREATH.get());
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> out, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        List<Component> names = new ArrayList<>();
        breath(stack).forEachEffect(e -> names.add(Component.translatable(e.getDescriptionId())), 1);
        out.accept(Component.translatable("item.darktorch.beak.held", names.isEmpty() ? Component.translatable("item.darktorch.beak.nothing") : net.minecraft.network.chat.ComponentUtils.formatList(names, Component.literal(", "))).withStyle(ChatFormatting.GRAY));
    }

    /** Breathed out: everything in the cone takes the cloud at the strength it was taken. Returns how many. */
    public static int exhale(ServerPlayer p, PotionContents gas) {
        ServerLevel level = p.level();
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        List<MobEffectInstance> effects = new ArrayList<>();
        gas.forEachEffect(effects::add, 1);
        int n = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(CONE), e -> e != p && e.isAlive())) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d > CONE || d < 1e-3 || to.normalize().dot(look) < CONE_COS) continue;
            for (MobEffectInstance effect : effects) {
                if (effect.getEffect().value().isInstantaneous()) effect.getEffect().value().applyInstantaneousEffect(level, p, p, e, effect.getAmplifier(), 1);
                else e.addEffect(new MobEffectInstance(effect), p);
            }
            n++;
        }
        for (int i = 1; i <= 8; i++)
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_SMOKE, eye.x + look.x * i, eye.y + look.y * i, eye.z + look.z * i, 3 + i, i * 0.2, i * 0.2, i * 0.2, 0);
        level.playSound(null, p.blockPosition(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.6f, 0.6f);
        return n;
    }

    /** The cloud the wearer stands in now, as a breath, or empty. */
    static PotionContents around(ServerPlayer p) {
        for (AreaEffectCloud c : p.level().getEntitiesOfClass(AreaEffectCloud.class, p.getBoundingBox().inflate(0.5))) {
            double dx = p.getX() - c.getX(), dz = p.getZ() - c.getZ();
            PotionContents in = java.util.Objects.requireNonNullElse(c.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS), PotionContents.EMPTY);
            if (dx * dx + dz * dz <= c.getRadius() * c.getRadius() && in.hasEffects()) return in;
        }
        if (HodRelics.inGas(p)) return CYLINDER_GAS;
        return PotionContents.EMPTY;
    }

    /** Every 10 ticks: an empty Beak takes the first cloud it meets; a full one takes a new one only if you sneak in it for a second. */
    static void breathes(ServerPlayer p) {
        List<ItemStack> places = Relics.places(p);
        for (int i = 0; i < places.size(); i++) {
            ItemStack worn = places.get(i);
            if (!worn.is(Relics.BEAK.get())) continue;
            PotionContents in = around(p);
            if (!in.hasEffects() || in.equals(breath(worn))) {
                p.getPersistentData().remove(SNEAKING);
                return;
            }
            boolean take = !breath(worn).hasEffects();
            if (!take && p.isShiftKeyDown()) {
                int held = p.getPersistentData().getIntOr(SNEAKING, 0) + 10;
                p.getPersistentData().putInt(SNEAKING, held);
                take = held >= SNEAK_IN;
            } else p.getPersistentData().remove(SNEAKING);
            if (!take) return;
            ItemStack now = worn.copy();
            now.set(Relics.BREATH.get(), in);
            Relics.put(p, i, now);
            p.getPersistentData().remove(SNEAKING);
            p.level().playSound(null, p.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.5f, 0.6f);
            return;
        }
    }

    /** No cloud's effect takes hold of a wearer. */
    static void clean(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable event) {
        if (event.getEffectSource() instanceof AreaEffectCloud && Relics.isWorn(event.getEntity(), Relics.BEAK.get()))
            event.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** Nor does a cloud's instant harm (dragon's breath, a lingering potion of harming). */
    static void cleanAir(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof AreaEffectCloud && Relics.isWorn(event.getEntity(), Relics.BEAK.get())) event.setCanceled(true);
    }

    static boolean breathesFreely(Player p) {
        return Relics.isWorn(p, Relics.BEAK.get());
    }
}
