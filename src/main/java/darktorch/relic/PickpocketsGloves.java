package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Pickpocket's Gloves (relics/round-2026-12-30-a.md, section 2 as mended, and AL's rulings of 30 Dec 23:40 UTC): Yetzirah, hands.
 * Right-click the back of a player, a mob or a boss with an empty hand and take one random thing it carries. From a player: anything
 * in the pack, unique relics included, but never their armour, either hand or a worn relic (AL), at most 16 of a stack, once a real
 * day for each thief and victim (AL: "Yes"), only where players may fight, and never from someone in the Belt of Truth. They hear it
 * and are told what went. From a creature: one thing from an extra roll of its own drops, once a game day; a boss never gives its
 * relic. A creature marked as paid by the Crown of Tithes gives nothing, and the gloves leave the same mark. 10 seconds between
 * thefts; nothing is taken if the thief's pack is full.
 */
public final class PickpocketsGloves {
    private PickpocketsGloves() {}

    public static final int BETWEEN = 200, MOST = 16;
    public static final long REAL_DAY = 24L * 60 * 60 * 1000, GAME_DAY = 24000;
    /** Behind them: the thief is at least this far round from where they face. */
    static final double BEHIND = -0.2;
    private static final String NEXT = "darktorch_pickpocket_next", ROBBED = "darktorch_pickpocket_robbed", PICKED = "darktorch_pickpocket_picked";

    public enum Why { TAKEN, NOT_WORN, NOT_BEHIND, TOO_SOON, ALREADY, NOTHING, FULL, KEPT, NOT_HERE }

    static void clicked(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer p) || !p.getMainHandItem().isEmpty() || !(event.getTarget() instanceof LivingEntity victim)) return;
        if (!Relics.isWorn(p, Relics.PICKPOCKETS_GLOVES.get())) return;
        Why why = steal(p, victim);
        if (why == Why.NOT_BEHIND || why == Why.NOT_WORN) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        if (why != Why.TAKEN) p.sendOverlayMessage(Component.translatable("item.darktorch.pickpockets_gloves." + why.name().toLowerCase(java.util.Locale.ROOT)));
    }

    /** Whether the thief is at its back. */
    public static boolean behind(Entity thief, LivingEntity victim) {
        Vec3 facing = Vec3.directionFromRotation(0, victim.getYRot());
        Vec3 to = thief.position().subtract(victim.position()).multiply(1, 0, 1);
        return to.lengthSqr() > 1.0E-4 && facing.dot(to.normalize()) < BEHIND;
    }

    public static Why steal(ServerPlayer p, LivingEntity victim) {
        if (!Relics.isWorn(p, Relics.PICKPOCKETS_GLOVES.get())) return Why.NOT_WORN;
        if (!behind(p, victim)) return Why.NOT_BEHIND;
        ServerLevel level = p.level();
        CompoundTag mine = p.getPersistentData();
        if (level.getGameTime() < mine.getLongOr(NEXT, Long.MIN_VALUE / 2)) return Why.TOO_SOON;
        if (p.getInventory().getFreeSlot() < 0) return Why.FULL;
        ItemStack got;
        if (victim instanceof ServerPlayer v) {
            if (BeltOfTruth.keeps(v)) return Why.KEPT;
            if (!darktorch.abyss.AbyssRules.canHurt(v) || !p.canHarmPlayer(v)) return Why.NOT_HERE;
            CompoundTag robbed = mine.getCompoundOrEmpty(ROBBED);
            long now = System.currentTimeMillis();
            if (now - robbed.getLongOr(v.getStringUUID(), Long.MIN_VALUE / 2) < REAL_DAY) return Why.ALREADY;
            got = pick(v, level.getRandom());
            if (got.isEmpty()) return Why.NOTHING;
            robbed.putLong(v.getStringUUID(), now);
            mine.put(ROBBED, robbed);
            v.sendSystemMessage(Component.translatable("item.darktorch.pickpockets_gloves.robbed", got.getHoverName(), got.getCount()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.PLAYERS, 0.6f, 1.4f);
        } else {
            CompoundTag its = victim.getPersistentData();
            if (victim instanceof Mob m && CrownOfTithes.paid(m)) return Why.ALREADY;
            if (level.getGameTime() - its.getLongOr(PICKED, Long.MIN_VALUE / 2) < GAME_DAY) return Why.ALREADY;
            got = roll(level, p, victim);
            its.putLong(PICKED, level.getGameTime());
            if (victim instanceof Mob m) CrownOfTithes.marked(m);
            if (got.isEmpty()) return Why.NOTHING;
        }
        mine.putLong(NEXT, level.getGameTime() + BETWEEN);
        if (!p.getInventory().add(got)) p.spawnAtLocation(level, got);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.7f, 1.6f);
        level.sendParticles(ParticleTypes.GLOW, victim.getX(), victim.getY() + victim.getBbHeight() * 0.55, victim.getZ(), 4, 0.15, 0.15, 0.15, 0.01);
        return Why.TAKEN;
    }

    /** One random thing from their pack: never the hotbar slot in their hand, the other hand, armour, or worn relics (those aren't in the pack at all). */
    static ItemStack pick(ServerPlayer v, net.minecraft.util.RandomSource r) {
        var pack = v.getInventory().getNonEquipmentItems();
        List<Integer> can = new ArrayList<>();
        for (int i = 0; i < pack.size(); i++) if (!pack.get(i).isEmpty() && i != v.getInventory().getSelectedSlot()) can.add(i);
        if (can.isEmpty()) return ItemStack.EMPTY;
        ItemStack s = pack.get(can.get(r.nextInt(can.size())));
        ItemStack took = s.split(Math.min(MOST, s.getCount()));
        v.getInventory().setChanged();
        return took;
    }

    /** One thing from an extra roll of its own drops; never a relic, so a boss keeps its own. */
    static ItemStack roll(ServerLevel level, ServerPlayer p, LivingEntity victim) {
        List<ItemStack> out = new ArrayList<>();
        victim.getLootTable().ifPresent(k -> victim.dropFromLootTable(level, p.damageSources().playerAttack(p), false, k, out::add));
        out.removeIf(s -> s.isEmpty() || s.getItem() instanceof RelicItem || s.getItem() instanceof PlacedRelicItem);
        if (out.isEmpty()) return ItemStack.EMPTY;
        ItemStack s = out.get(level.getRandom().nextInt(out.size()));
        return s.split(Math.min(MOST, s.getCount()));
    }

    /** For tests. */
    public static void forget(ServerPlayer p) {
        p.getPersistentData().remove(NEXT);
        p.getPersistentData().remove(ROBBED);
    }
}
