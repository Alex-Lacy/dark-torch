package darktorch.relic;

import darktorch.DarkTorchMod;
import darktorch.king.Worth;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * The Crown of Tithes (relics/build-entries/05-chesed.md, with the council's fix): king of what is owed. Once every 2 minutes the
 * first mob below a miniboss to notice you kneels, lays down what it would have dropped, and leaves you alone unless you strike it;
 * killed later, it drops nothing. Every tenth tribute the crown takes a Fair stack (Worth 50 or more, never a relic, looking inside
 * boxes and bags) from your pack, or with none, two hearts of your maximum for an hour. Pay early with the crown in one hand and a
 * Fair stack in the other. The count stays on the crown. Provisional, for AL's review.
 */
public final class CrownOfTithes extends RelicItem {
    public static final int EVERY = 20 * 120, TENTH = 10, FAIR = 50, DEBT_LASTS = 20 * 60 * 60, KNEELS = 60;
    private static final String NEXT = "darktorch_tithe_next", PAID = "darktorch_tithe_paid", OWED_UNTIL = "darktorch_tithe_debt";
    private static final Identifier DEBT = DarkTorchMod.id("crown_of_tithes");

    public CrownOfTithes(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> out, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        out.accept(Component.translatable("item.darktorch.crown_of_tithes.owed", studs(stack)).withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    public static int studs(ItemStack crown) {
        return crown.getOrDefault(Relics.STUDS.get(), 0);
    }

    /** Paying early: the crown in your hand, a Fair stack in the other. */
    @Override
    public InteractionResult use(Level level, Player p, InteractionHand hand) {
        ItemStack crown = p.getItemInHand(hand), offered = p.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (studs(crown) == 0 || !fair(offered)) return InteractionResult.PASS;
        if (level instanceof ServerLevel) {
            offered.setCount(0);
            crown.set(Relics.STUDS.get(), 0);
            level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 0.7f);
        }
        return InteractionResult.SUCCESS;
    }

    static boolean fair(ItemStack s) {
        return !s.isEmpty() && Grade.of(s) == null && Worth.of(s) >= FAIR;
    }

    /** May this mob pay? Not bosses, minibosses or anything as big, and not one that has paid already. */
    static boolean pays(Mob m) {
        return !ClarentItem.great(m) && !ClarentItem.huge(m) && !m.getPersistentData().contains(PAID);
    }

    /** Marked as paid by someone else's hand, Pickpocket's Gloves: it gives nothing more, but owes no peace to anyone. */
    static void marked(Mob m) {
        if (!m.getPersistentData().contains(PAID)) m.getPersistentData().putString(PAID, "");
    }

    public static boolean paid(Mob m) {
        return m.getPersistentData().contains(PAID);
    }

    static void noticed(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob m) || !(event.getNewAboutToBeSetTarget() instanceof ServerPlayer p) || !(m.level() instanceof ServerLevel level)) return;
        // A mob that has paid leaves its king alone, until he strikes it.
        if (paid(m)) {
            if (p.getUUID().toString().equals(m.getPersistentData().getStringOr(PAID, "")) && m.getLastHurtByMob() != p) event.setCanceled(true);
            return;
        }
        if (!pays(m) || p.isSpectator()) return;
        int place = place(p);
        if (place < 0 || level.getGameTime() < p.getPersistentData().getLongOr(NEXT, Long.MIN_VALUE / 2)) return;
        event.setCanceled(true);
        kneel(level, m, p, place);
    }

    private static int place(Player p) {
        List<ItemStack> places = Relics.places(p);
        for (int i = 0; i < places.size(); i++) if (places.get(i).is(Relics.CROWN_OF_TITHES.get())) return i;
        return -1;
    }

    /** It goes down on one knee and lays down what it would have dropped. */
    public static void kneel(ServerLevel level, Mob m, ServerPlayer p, int place) {
        p.getPersistentData().putLong(NEXT, level.getGameTime() + EVERY);
        m.getPersistentData().putString(PAID, p.getUUID().toString());
        m.setTarget(null);
        m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, KNEELS, 9, false, false));
        m.getLootTable().ifPresent(k -> m.dropFromLootTable(level, p.damageSources().playerAttack(p), true, k));
        level.sendParticles(ParticleTypes.GLOW, m.getX(), m.getY() + m.getBbHeight() * 0.7, m.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
        level.playSound(null, m.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.2f);
        ItemStack crown = Relics.places(p).get(place).copy();
        int n = studs(crown) + 1;
        if (n >= TENTH) {
            tenth(p);
            n = 0;
        }
        crown.set(Relics.STUDS.get(), n);
        Relics.put(p, place, crown);
    }

    /** The tenth: a Fair stack out of your pack, or out of a box or bag in it; or with none, two hearts for an hour. */
    public static void tenth(ServerPlayer p) {
        record Found(ItemStack holder, int inside) {}
        List<Found> fair = new ArrayList<>();
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (fair(s)) fair.add(new Found(s, -1));
            ItemContainerContents box = s.get(DataComponents.CONTAINER);
            if (box != null) {
                var held = box.itemCopies().toList();
                for (int k = 0; k < held.size(); k++) if (fair(held.get(k))) fair.add(new Found(s, k));
            }
        }
        if (fair.isEmpty()) {
            p.getPersistentData().putLong(OWED_UNTIL, p.level().getGameTime() + DEBT_LASTS);
            owed(p);
            p.sendOverlayMessage(Component.translatable("relic.darktorch.crown_of_tithes.hearts"));
            return;
        }
        Found f = fair.get(p.getRandom().nextInt(fair.size()));
        if (f.inside < 0) {
            p.sendOverlayMessage(Component.translatable("relic.darktorch.crown_of_tithes.took", f.holder.getHoverName()));
            f.holder.setCount(0);
        } else {
            List<ItemStack> held = new ArrayList<>(f.holder.get(DataComponents.CONTAINER).itemCopies().toList());
            p.sendOverlayMessage(Component.translatable("relic.darktorch.crown_of_tithes.took", held.get(f.inside).getHoverName()));
            held.set(f.inside, ItemStack.EMPTY);
            f.holder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(held));
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 1f, 0.6f);
    }

    /** Every 10 ticks: two hearts owed for the hour, or not. */
    public static void owed(ServerPlayer p) {
        boolean owes = p.level().getGameTime() < p.getPersistentData().getLongOr(OWED_UNTIL, Long.MIN_VALUE / 2);
        Rings.set(p, Attributes.MAX_HEALTH, DEBT, owes ? -4 : 0, AttributeModifier.Operation.ADD_VALUE);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    /** A mob that has paid drops nothing when killed later. */
    static void drops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Mob m && paid(m)) event.setCanceled(true);
    }

    /** For tests. */
    public static void forget(Player p) {
        p.getPersistentData().remove(NEXT);
        p.getPersistentData().remove(OWED_UNTIL);
    }
}
